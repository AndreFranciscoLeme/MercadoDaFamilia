# Mercado da Família

Aplicativo Android nativo (**Kotlin + Jetpack Compose + Material 3 + Room**) para lista de compras compartilhada entre **André** e **Francielly**, com **Modo Mercado**, total do carrinho em tempo real e histórico de preços normalizados (`R$/kg`, `R$/L`, `R$/un`) para detectar promoção de verdade × promoção-ilusão.

## O que já está pronto
- **Visual iOS branco com soft glass** (fundos pastel menta/pêssego/azul bebê, cards e barra inferior flutuante em vidro fosco, verde iOS nos botões principais).
- **5 abas:** `Lista` · `Mercado` · `Frequentes` · `Preços` · `Histórico`.
- **Offline-first com Room:** funciona sem sinal dentro do supermercado (UUIDs, soft delete com `deleted_at`, `updated_at`).
- **Dados iniciais reais (sem fictícios):**
  - 3 mercados: **Supermercado Sampaio**, **Supermercado Piracicaba**, **Supermercado Lane**.
  - 1 item inicial: **Toddy**, `1,8 kg`, `1 un`, **Mercearia**, prioridade **Acabando**, adicionado por **André**.
- **Testes automatizados** (`MercadoCalculoTest.kt`): total do carrinho, preço normalizado (`kg`/`L`/`un`), selos **Barato / Normal / Caro** (±10% com 3+ registros e *Montando referência* com <3), itens *a pesar*, total parcial e diferença no fechamento.
- **SQL completo do Supabase** em `supabase/schema.sql` (tabelas + RLS por família + Realtime + bucket de fotos `receipts`).

## Passo a passo para conectar o Supabase (sincronização em tempo real)
1. Crie um projeto gratuito em [supabase.com](https://supabase.com).
2. Abra **SQL Editor** e execute todo o conteúdo de `supabase/schema.sql`.
3. Em **Authentication → Providers**, ative **Google** (para login com conta Google).
4. Copie **Project URL** e **anon public key** em **Settings → API**.
5. No arquivo `gradle.properties` (ou variáveis do GitHub Actions), adicione:
   ```properties
   SUPABASE_URL=https://SEU-PROJETO.supabase.co
   SUPABASE_ANON_KEY=SUA_CHAVE_ANON
   ```
6. Recompile e instale o APK nos dois celulares.
7. O primeiro usuário cria a família e compartilha o `invite_code`; o segundo entra com o mesmo código.

## Compilar e testar localmente
```bash
gradle testDebugUnitTest assembleDebug
```
O APK será gerado em:
`app/build/outputs/apk/debug/app-debug.apk`
