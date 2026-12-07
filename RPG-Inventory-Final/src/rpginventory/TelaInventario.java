package rpginventory;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.IOException;

public class TelaInventario extends JFrame {
    private Inventario inventario;
    private JTextField nome = new JTextField(), quantidade = new JTextField(), valor = new JTextField(), detalhe = new JTextField(), pesquisa = new JTextField(15);
    private JComboBox<String> tipo = new JComboBox<>(new String[]{"Arma", "Armadura", "Pocao"});
    private JCheckBox somentePocoes = new JCheckBox("Mostrar somente poções");
    private JLabel rotulo = new JLabel("Dano"), status = new JLabel("Selecione um item para editar.");
    private DefaultTableModel modelo = new DefaultTableModel(new String[]{"Código","Nome","Tipo","Quantidade","Ouro","Detalhe"},0) {
        public boolean isCellEditable(int linha,int coluna) { return false; }
    };
    private JTable tabela = new JTable(modelo);
    public TelaInventario() {
        super("RPG Inventory - Inventário do aventureiro");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(920,590); setLocationRelativeTo(null);
        try { inventario = new Inventario(); } catch (IOException e) {
            JOptionPane.showMessageDialog(null,"Não foi possível carregar o inventário: "+e.getMessage()); dispose(); return;
        }
        JPanel painel = new JPanel(new BorderLayout(12,12));
        painel.setBorder(BorderFactory.createEmptyBorder(18,18,18,18));
        setContentPane(painel);
        JLabel titulo = new JLabel("RPG INVENTORY | Mochila do aventureiro");
        titulo.setFont(new Font("SansSerif",Font.BOLD,23)); titulo.setForeground(new Color(77,49,112));
        painel.add(titulo,BorderLayout.NORTH);
        JPanel centro = new JPanel(new BorderLayout(10,10)); painel.add(centro,BorderLayout.CENTER);
        JPanel formulario = new JPanel(new GridLayout(5,2,8,8));
        formulario.setBorder(BorderFactory.createTitledBorder("Dados do item"));
        formulario.add(new JLabel("Nome")); formulario.add(nome);
        formulario.add(new JLabel("Tipo")); formulario.add(tipo);
        formulario.add(new JLabel("Quantidade")); formulario.add(quantidade);
        formulario.add(new JLabel("Valor em ouro")); formulario.add(valor);
        formulario.add(rotulo); formulario.add(detalhe);
        centro.add(formulario,BorderLayout.NORTH);
        JPanel lista = new JPanel(new BorderLayout(6,6)); centro.add(lista,BorderLayout.CENTER);
        JPanel filtros = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filtros.add(new JLabel("Pesquisar nome ou código:")); filtros.add(pesquisa);
        JButton buscar = new JButton("Pesquisar"); filtros.add(buscar); filtros.add(somentePocoes);
        lista.add(filtros,BorderLayout.NORTH); lista.add(new JScrollPane(tabela),BorderLayout.CENTER);
        tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION); tabela.setRowHeight(25);
        JPanel inferior = new JPanel(new BorderLayout()); painel.add(inferior,BorderLayout.SOUTH);
        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.LEFT)); inferior.add(botoes,BorderLayout.NORTH); inferior.add(status,BorderLayout.SOUTH);
        JButton adicionar = new JButton("Adicionar"), atualizar = new JButton("Atualizar"), remover = new JButton("Remover"), listar = new JButton("Listar todos"), limpar = new JButton("Limpar campos");
        for (JButton b : new JButton[]{adicionar,atualizar,remover,listar,limpar}) botoes.add(b);
        tipo.addActionListener(e -> rotulo.setText(tipo.getSelectedIndex()==0?"Dano":tipo.getSelectedIndex()==1?"Defesa":"Efeito"));
        adicionar.addActionListener(e -> executar(1)); atualizar.addActionListener(e -> executar(2)); remover.addActionListener(e -> executar(3));
        listar.addActionListener(e -> { pesquisa.setText(""); somentePocoes.setSelected(false); listar(); });
        buscar.addActionListener(e -> listar()); pesquisa.addActionListener(e -> listar()); somentePocoes.addActionListener(e -> listar()); limpar.addActionListener(e -> limpar());
        tabela.getSelectionModel().addListSelectionListener(e -> { if (!e.getValueIsAdjusting() && tabela.getSelectedRow() >= 0) preencher(); });
        listar();
    }
    private String texto(JTextField campo) {
        String t = campo.getText().trim();
        if (t.isEmpty() || t.contains(";") || t.contains("\n") || t.contains("\r")) throw new IllegalArgumentException("Preencha os textos sem ponto e vírgula.");
        return t;
    }
    private Item criar(int codigo) {
        String n = texto(nome); int q = Integer.parseInt(quantidade.getText().trim());
        double v = Double.parseDouble(valor.getText().trim().replace(',','.'));
        if (q < 1 || v < 0 || !Double.isFinite(v)) throw new IllegalArgumentException("Quantidade deve ser positiva e valor não negativo.");
        if (tipo.getSelectedIndex()==2) return new Pocao(codigo,n,q,v,texto(detalhe));
        int d = Integer.parseInt(detalhe.getText().trim());
        if (d < 0) throw new IllegalArgumentException("Dano ou defesa não pode ser negativo.");
        if (tipo.getSelectedIndex()==0) return new Arma(codigo,n,q,v,d);
        return new Armadura(codigo,n,q,v,d);
    }
    private int codigoSelecionado() {
        if (tabela.getSelectedRow()<0) throw new IllegalArgumentException("Selecione um item na tabela.");
        return (Integer)modelo.getValueAt(tabela.getSelectedRow(),0);
    }
    private void executar(int operacao) {
        try {
            switch (operacao) {
                case 1: inventario.adicionar(criar(inventario.gerarCodigo())); break;
                case 2: inventario.atualizar(criar(codigoSelecionado())); break;
                case 3:
                    int codigo = codigoSelecionado();
                    if (JOptionPane.showConfirmDialog(this,"Remover este item?","Confirmar",JOptionPane.YES_NO_OPTION)!=JOptionPane.YES_OPTION) return;
                    inventario.remover(codigo); break;
            }
            limpar(); pesquisa.setText(""); somentePocoes.setSelected(false); listar(); status.setText("Operação concluída. Dados salvos em inventario.csv.");
        } catch (NumberFormatException e) { JOptionPane.showMessageDialog(this,"Digite números válidos nos campos numéricos."); }
        catch (IllegalArgumentException | IOException e) { JOptionPane.showMessageDialog(this,e.getMessage()); }
    }
    private void listar() {
        modelo.setRowCount(0);
        String busca = pesquisa.getText().trim().toLowerCase();
        for (Item i : inventario.listar()) {
            if (somentePocoes.isSelected() && !(i instanceof Pocao)) continue;
            if (!i.getNome().toLowerCase().contains(busca) && !String.valueOf(i.getCodigo()).equals(busca)) continue;
            modelo.addRow(new Object[]{i.getCodigo(),i.getNome(),i.getTipo(),i.getQuantidade(),i.getValor(),ArquivoInventario.detalhe(i)});
        }
        status.setText(modelo.getRowCount()+" item(ns) exibido(s).");
    }
    private void preencher() {
        Item i = inventario.buscarPorCodigo(codigoSelecionado());
        nome.setText(i.getNome()); tipo.setSelectedItem(i.getTipo()); quantidade.setText(""+i.getQuantidade()); valor.setText(""+i.getValor()); detalhe.setText(ArquivoInventario.detalhe(i));
    }
    private void limpar() { tabela.clearSelection(); nome.setText(""); quantidade.setText(""); valor.setText(""); detalhe.setText(""); tipo.setSelectedIndex(0); }
}
