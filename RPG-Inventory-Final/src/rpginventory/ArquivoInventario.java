package rpginventory;
import java.io.*;
import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;

public class ArquivoInventario {
    private static final Path ARQUIVO = Paths.get("inventario.csv");
    public static String detalhe(Item item) {
        if (item instanceof Arma) return "" + ((Arma)item).getDano();
        if (item instanceof Armadura) return "" + ((Armadura)item).getDefesa();
        return ((Pocao)item).getEfeito();
    }
    public static void salvar(ArrayList<Item> itens) throws IOException {
        Path temporario = Files.createTempFile(ARQUIVO.toAbsolutePath().getParent(), "inventario", ".tmp");
        try {
            try (BufferedWriter w = Files.newBufferedWriter(temporario, StandardCharsets.UTF_8)) {
                w.write("codigo;tipo;nome;quantidade;valor;detalhe"); w.newLine();
                for (Item i : itens) {
                    w.write(i.getCodigo()+";"+i.getTipo()+";"+i.getNome()+";"+i.getQuantidade()+";"+i.getValor()+";"+detalhe(i));
                    w.newLine();
                }
            }
            Files.move(temporario, ARQUIVO, StandardCopyOption.REPLACE_EXISTING);
        } finally { Files.deleteIfExists(temporario); }
    }
    public static ArrayList<Item> carregar() throws IOException {
        ArrayList<Item> itens = new ArrayList<Item>();
        if (!Files.exists(ARQUIVO)) return itens;
        try (BufferedReader r = Files.newBufferedReader(ARQUIVO, StandardCharsets.UTF_8)) {
            if (!"codigo;tipo;nome;quantidade;valor;detalhe".equals(r.readLine())) throw new IOException("Cabeçalho inválido.");
            String linha;
            while ((linha = r.readLine()) != null) {
                String[] p = linha.split(";", -1);
                if (p.length != 6) throw new IOException("Registro inválido.");
                int c = Integer.parseInt(p[0]), q = Integer.parseInt(p[3]);
                double v = Double.parseDouble(p[4]);
                switch (p[1]) {
                    case "Arma": itens.add(new Arma(c,p[2],q,v,Integer.parseInt(p[5]))); break;
                    case "Armadura": itens.add(new Armadura(c,p[2],q,v,Integer.parseInt(p[5]))); break;
                    case "Pocao": itens.add(new Pocao(c,p[2],q,v,p[5])); break;
                    default: throw new IOException("Tipo inválido.");
                }
            }
        } catch (NumberFormatException e) { throw new IOException("Arquivo com dados inválidos.",e); }
        return itens;
    }
}
