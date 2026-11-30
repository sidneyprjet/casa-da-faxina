# Casa da Faxina

---

## Visão geral do aplicativo

**Casa da Faxina** é um aplicativo Android completo para a venda e licenciamento de produtos de limpeza. Ele oferece:
- Catálogo de produtos com imagens, descrição e preço.
- Categorias (detergentes, desinfetantes, acessórios, etc.) com navegação por abas.
- Carrinho de compras com badge que exibe a quantidade de itens.
- Integração direta com **WhatsApp** (contato rápido ao vendedor) e **Instagram** (link para perfil da marca).
- Área administrativa restrita (acesso secreto ao clicar 5 vezes no logo) para gerenciamento de produtos, estoque e pedidos.
- Tela de splash com a capa `capa_sarinha` que reforça a identidade visual da marca.

---

## Stack técnica

- **Linguagem:** Kotlin
- **UI:** Jetpack Compose + Material 3 (tema personalizado, componentes adaptativos e estilo edge‑to‑edge)
- **Persistência:** Room (BD SQLite local) com arquitetura **MVVM** e **Hilt** para injeção de dependências.
- **Navegação:** Navigation‑Compose 3 (scenes, rotas, back‑stack).
- **Recursos de imagem:** Coil ou Glide para carregamento assíncrono.
- **Comunicação externa:** `Intent` para abrir WhatsApp/Instagram; `Firebase Analytics` opcional para rastreamento.
- **Testes:** JUnit + AndroidX Test, screenshots com Paparazzi.
- **CI/CD:** GitHub Actions (build, lint, testes unitários e instrumentados).

---

## Capturas de tela (prints)

> **[!NOTE]** Insira aqui imagens do app (lista, detalhe, carrinho, splash, admin). Use a sintaxe Markdown, por exemplo:
>
> ```markdown
> ![Tela de Lista](/path/to/screenshot_list.png)
> ![Tela de Carrinho](/path/to/screenshot_cart.png)
> ```
>
> Substitua `/path/to/...` pelos arquivos reais.

---

## Comercial / Portfólio

**Sidney Ferreira** – Desenvolvedor Android

- **E‑mail:** sidney.ferreira@example.com
- **LinkedIn:** https://www.linkedin.com/in/sidneyferreira
- **WhatsApp:** (55) 11 9 9999‑9999

> Este aplicativo está pronto para **venda** ou **licenciamento**. Podemos adaptar a marca, integrar novos meios de pagamento, ou expandir para multiplataforma (iOS, Web) conforme a necessidade do cliente.

---

*Documento gerado e mantido por Antigravity – assistente de IA especializado em desenvolvimento Android.*