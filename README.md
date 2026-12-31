# API de Gestão de Pedidos

Projeto de estudo e aprendizado que simula regras comuns de uma API de pedidos, com separação entre entidades, serviços e controllers.

## Regras de negócio e validações

### Cupons

- Um cupom só pode ser aplicado quando a data atual não ultrapassa sua validade, ainda há usos disponíveis e o subtotal do pedido atende ao valor mínimo. A validação ocorre ao aplicar o cupom e novamente ao confirmar o pedido.
- O uso é contabilizado na confirmação, não na criação do pedido. Cancelar um pedido confirmado estorna um uso do cupom.
- O desconto pode ser de valor fixo ou percentual. O percentual não pode superar 100%, e o desconto aplicado nunca ultrapassa o subtotal do pedido.
- O código é obrigatório, não pode conter apenas espaços, tem limite de 60 caracteres e é normalizado para maiúsculas. O banco exige que seja único.
- O desconto deve ser positivo; o valor mínimo não pode ser negativo; a validade não pode estar no passado; e o limite de usos deve ser maior que zero.

### Pedidos e estoque

- Um pedido precisa ter ao menos um item para ser confirmado.
- Cada item deve referenciar um produto e ter quantidade positiva.
- Antes de confirmar, a disponibilidade é verificada para todos os itens. Se algum produto não tiver estoque suficiente, a confirmação falha sem retirar estoque dos demais.
- Ao confirmar, as quantidades dos itens são retiradas do estoque. Ao cancelar um pedido confirmado, as quantidades são devolvidas.
- Pedidos começam com status `ABERTO`. Só pedidos abertos podem ter itens ou cupom alterados. Pedidos cancelados não podem ser cancelados novamente; pedidos confirmados não podem ser confirmados novamente.
- A exclusão física é permitida apenas para pedidos abertos, preservando o histórico dos pedidos confirmados ou cancelados.
- O mesmo produto é consolidado em um único item no pedido. Cada item registra a quantidade, o preço unitário usado no pedido e seu subtotal; o pedido recalcula subtotal, desconto e valor final a partir desses itens.
- O preço do produto não pode ser negativo e seu estoque não pode ser menor que zero. A quantidade retirada ou reposta deve ser positiva.

## Testes relacionados às regras

Os testes de domínio em `OrderDomainTest` verificam:

- Confirmação de pedido: baixa de estoque, registro de uso do cupom e impedimento de confirmar novamente.
- Cancelamento de pedido confirmado: reposição do estoque e estorno do uso do cupom; também impede cancelar duas vezes.
- Falha de confirmação quando um item excede o estoque disponível, sem alterar o estoque de nenhum produto.
- Agrupamento de itens do mesmo produto e cálculo de subtotal, desconto percentual e valor final.
- Rejeição de cupom expirado, esgotado ou aplicado abaixo do valor mínimo, além da rejeição de desconto percentual superior a 100%.
- Substituição de itens de um pedido aberto e recálculo do subtotal.

Há também um teste de inicialização do contexto Spring (`ApiGestorPedidosApplicationTests`). A suíte atual testa as regras no domínio e a inicialização da aplicação; não há testes de integração específicos para os endpoints HTTP.
