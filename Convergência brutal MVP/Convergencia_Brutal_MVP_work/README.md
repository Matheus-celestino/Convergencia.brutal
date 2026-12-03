# Convergência brutal

Aplicação desktop em Java Swing com SQLite (projeto Maven, Java 17+).

## Fluxo
1. Ao abrir, um popup pede a **senha**: **Entrar** (perfil existente) ou **Criar novo perfil** (vai direto para o cadastro).
2. Tela inicial (título + 3 botões verdes iguais): **Cadastrar personagem**, **Ver ficha**, **Rolar dados**.
3. **Cadastrar personagem**: nome, vertente (1–5), C/M/E/V, stats (calculados nas vertentes 1–4; digitados na 5), habilidades (descrição, tipo, custo) e perícias (nome, maestria).
   - Regra: **habilidades + soma das maestrias das perícias = QA** do personagem (o botão Salvar só aceita quando os pontos fecham).
4. **Ver ficha**: usa o perfil logado (sem campo de ID). Layout: nome / vertente / HP-NP-QA-PE no topo, C-M-E-V à esquerda, perícias à direita, habilidades embaixo.
   - **HP e PE** mostram `atual/total` e têm setas para diminuir/aumentar o valor atual (de 0 até o total); a alteração é salva na hora.
   - Clicar numa perícia rola d20 × maestria, pega o melhor resultado e soma ao NP; o resultado aparece na própria ficha.
5. **logoff** (botão discreto no canto inferior direito da tela inicial e da ficha): na ficha salva o HP/PE atuais e volta ao popup de acesso, onde dá para entrar em outro perfil ou criar um novo e cadastrar outro personagem.
6. **Rolar dados**: popup com setas para quantidade (1–100) e lados (d4, d6, d8, d10, d12, d20, d100).

## Banco (`convergencia_brutal_v2.db`, criado automaticamente)
Tabelas: `usuarios`, `personagem`, `fichas`, `stats`, `habilidades`, `pericias`, `rolagens`.
A chave primária de `personagem` (e das tabelas 1:1 `fichas` e `stats`) é a **chave derivada da senha** (SHA-256). A senha em si não é guardada; a conferência usa PBKDF2 com salt.
Consequência: cada senha tem **um** personagem.

## Executar
Abra como projeto Maven e rode `br.com.convergenciabrutal.App` (o Maven baixa `sqlite-jdbc`).
