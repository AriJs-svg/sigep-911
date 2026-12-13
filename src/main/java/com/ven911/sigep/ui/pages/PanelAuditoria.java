package com.ven911.sigep.ui.pages;

import com.ven911.sigep.config.ContextoApp;
import com.ven911.sigep.domain.RegistroAuditoria;
import com.ven911.sigep.ui.Navegador;
import com.ven911.sigep.ui.Recargable;
import com.ven911.sigep.ui.components.Campos;
import com.ven911.sigep.ui.components.Scroll;
import com.ven911.sigep.ui.components.Tarjeta;
import com.ven911.sigep.ui.theme.Tema;
import com.ven911.sigep.util.Fechas;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.util.ArrayList;
import java.util.List;

/** Consulta del registro de auditoria. */
public final class PanelAuditoria extends JPanel implements Recargable {

    private final ContextoApp contexto;
    private final JTextField buscar = Paginas.buscar(22);
    private final Campos.Selector<String> entidad;
    private final Campos.Selector<Integer> limite = Campos.selector(List.of(100, 300, 1000), l -> l + " registros");
    private final Modelo modelo = new Modelo();
    private final JTable tabla = new JTable(modelo);
    private final JLabel conteo = new JLabel(" ");

    public PanelAuditoria(Navegador nav, ContextoApp contexto) {
        super(new BorderLayout(0, 12));
        this.contexto = contexto;
        setOpaque(false);
        entidad = Campos.selectorOpcional(contexto.auditoria().entidades(), e -> e, "Todas las entidades");

        Tarjeta barra = Paginas.barra();
        barra.add(buscar);
        barra.add(entidad);
        barra.add(limite);
        add(barra, BorderLayout.NORTH);

        tabla.setRowHeight(30);
        tabla.setFont(Tema.fuente(Font.PLAIN, 11));
        tabla.getTableHeader().setFont(Tema.fuente(Font.BOLD, 10));
        tabla.setAutoCreateRowSorter(true);
        DefaultTableCellRenderer centrado = new DefaultTableCellRenderer();
        centrado.setHorizontalAlignment(JLabel.CENTER);
        tabla.getColumnModel().getColumn(0).setCellRenderer(centrado);
        tabla.getColumnModel().getColumn(2).setCellRenderer(centrado);
        tabla.getColumnModel().getColumn(0).setPreferredWidth(130);
        tabla.getColumnModel().getColumn(1).setPreferredWidth(110);
        tabla.getColumnModel().getColumn(2).setPreferredWidth(120);
        tabla.getColumnModel().getColumn(3).setPreferredWidth(210);
        tabla.getColumnModel().getColumn(4).setPreferredWidth(110);
        tabla.getColumnModel().getColumn(5).setPreferredWidth(420);

        JPanel centro = new JPanel(new BorderLayout(0, 8));
        centro.setOpaque(false);
        conteo.setFont(Tema.fuente(Font.PLAIN, 10));
        conteo.setForeground(Tema.SUAVE);
        centro.add(conteo, BorderLayout.NORTH);
        Tarjeta tarjeta = new Tarjeta(new BorderLayout());
        tarjeta.add(Scroll.conBorde(tabla), BorderLayout.CENTER);
        tarjeta.setPreferredSize(new Dimension(900, 500));
        centro.add(tarjeta, BorderLayout.CENTER);
        add(centro, BorderLayout.CENTER);

        Paginas.conectarBusqueda(buscar, this::recargar);
        entidad.addActionListener(e -> recargar());
        limite.addActionListener(e -> recargar());
        recargar();
    }

    @Override
    public void recargar() {
        List<RegistroAuditoria> registros = contexto.auditoria().consultar(Campos.texto(buscar), entidad.valor(),
                null, limite.valor());
        modelo.cargar(registros);
        conteo.setText(registros.size() + " registros · " + contexto.auditoria().total() + " en total");
    }

    private static final class Modelo extends AbstractTableModel {
        private final String[] columnas = {"Fecha", "Usuario", "Rol", "Accion", "Entidad", "Detalle"};
        private final List<RegistroAuditoria> filas = new ArrayList<>();

        private void cargar(List<RegistroAuditoria> registros) {
            filas.clear();
            filas.addAll(registros);
            fireTableDataChanged();
        }

        @Override
        public int getRowCount() {
            return filas.size();
        }

        @Override
        public int getColumnCount() {
            return columnas.length;
        }

        @Override
        public String getColumnName(int column) {
            return columnas[column];
        }

        @Override
        public Object getValueAt(int rowIndex, int columnIndex) {
            RegistroAuditoria registro = filas.get(rowIndex);
            return switch (columnIndex) {
                case 0 -> Fechas.visual(registro.fecha());
                case 1 -> registro.usuario();
                case 2 -> registro.rol() == null ? "—" : registro.rol().etiqueta();
                case 3 -> registro.accion();
                case 4 -> registro.entidad();
                default -> registro.detalle();
            };
        }
    }
}
