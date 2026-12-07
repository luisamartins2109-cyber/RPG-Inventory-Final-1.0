# RPG Inventory — Trabalho final de POO

Continuação do sistema de inventário em Java. Agora utiliza interface gráfica Swing e persistência em CSV.

## Funcionalidades
Cadastrar, listar, pesquisar, atualizar e remover armas, armaduras e poções. Selecione uma linha para editar ou excluir. O filtro por poções utiliza um checkbox. Os dados são validados e salvos automaticamente após cada alteração. O arquivo inventario.csv é lido na próxima execução. Não use ponto e vírgula nos campos de texto.


## Organização
Item, Arma, Armadura e Pocao: classes originais, com encapsulamento, herança e polimorfismo. Inventario: ArrayList e operações CRUD. ArquivoInventario: leitura e gravação CSV. TelaInventario: interface Swing. Main: inicialização da janela.
