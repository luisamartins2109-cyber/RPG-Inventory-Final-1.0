package rpginventory;
import java.util.ArrayList;
import java.io.IOException;

public class Inventario {
    private ArrayList<Item> itens = new ArrayList<Item>();
    private int proximoCodigo = 1;
    public Inventario() throws IOException {
        itens = ArquivoInventario.carregar();
        for (Item item : itens) {
            if (item.getCodigo() >= proximoCodigo) proximoCodigo = item.getCodigo() + 1;
        }
    }
    public int gerarCodigo() { return proximoCodigo++; }
    public ArrayList<Item> listar() { return new ArrayList<Item>(itens); }
    public Item buscarPorCodigo(int codigo) {
        for (Item item : itens) if (item.getCodigo() == codigo) return item;
        return null;
    }
    public void adicionar(Item item) throws IOException {
        ArrayList<Item> copia = listar();
        copia.add(item);
        salvar(copia);
    }
    public void atualizar(Item item) throws IOException {
        ArrayList<Item> copia = listar();
        for (int i = 0; i < copia.size(); i++) {
            if (copia.get(i).getCodigo() == item.getCodigo()) {
                copia.set(i, item); salvar(copia); return;
            }
        }
        throw new IllegalArgumentException("Item não encontrado.");
    }
    public void remover(int codigo) throws IOException {
        ArrayList<Item> copia = listar();
        Item item = buscarPorCodigo(codigo);
        if (item == null) throw new IllegalArgumentException("Item não encontrado.");
        copia.remove(item); salvar(copia);
    }
    private void salvar(ArrayList<Item> copia) throws IOException {
        ArquivoInventario.salvar(copia);
        itens = copia;
    }
}
