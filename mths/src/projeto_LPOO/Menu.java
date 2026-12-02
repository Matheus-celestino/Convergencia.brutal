
package projeto_LPOO;

import java.util.NoSuchElementException;
import java.util.Scanner;

public class Menu {

    public static void main(String[] args) {

        Scanner w = new Scanner(System.in);

        Personagem vros = new Personagem("", 0, 0);
        Ficha ficha = new Ficha(0, 0, 0, 0, 0);
        Stats stats = new Stats(0, 0, 0, 0, 0, vros, ficha);
        Habilidade habilidade = new Habilidade("", "", 0);
        Pericia pericia = new Pericia(0, 0, 0, "");

   //   Rolagemd20 rolagem_20 = new Rolagemd20(pericia, 0);
        Rolagem_geral rolagem_g = new Rolagem_geral(pericia, 0);

        Sessão sessão = new Sessão(true);
// personagem default pra testes
        Personagem c = new Personagem("madio", 5, 4545);
    	vros.getPer().add(c);
    	
        Ficha b = new Ficha(5, 5, 5, 0, 4545);
		ficha.getfichas().add(b);
		
		stats.getStats().add(new Stats(100, 2, 0, 14, 4545, c, b));
		
		Habilidade f = new Habilidade("corpo", "fumar sem ser percebido", 4545);
		habilidade.getHabilidades().add(f);
		
		Pericia tal = new Pericia (3, 20, 4545, "fumar");
		pericia.getpericias().add(tal);
	// 
        int escolha = 1;
        int id = 0;

        while (escolha != 0) {

            System.out.println(
                    "1. Cadastrar personagem\n"
                    + "2. Rolar dados\n"
                    + "3. Consultar personagem\n"
                    + "4. Iniciar sessão\n"
                    + "0. Sair"
            );

            try {

                escolha = Integer.parseInt(w.nextLine());
                boolean erro = true; 
                
                switch (escolha) {

                    case 1 -> {
                        
                        while (erro) {

                            erro = false;

                            try {

                                System.out.println("Defina uma senha de 4 dígitos:");

                                String senha = w.nextLine();

                                if (!senha.matches("\\d{4}")) {
                                    throw new senhaException(senha);
                                }

                                id = Integer.parseInt(senha);

                            }
                            catch (senhaException err) {

                                System.out.println(err.getMessage());
                                erro = true;

                            }
                            catch (NumberFormatException err) {

                                System.out.println("Senha inválida.");
                                erro = true;

                            }

                        }

                        vros.cadastrarPersonagem(id);
                        
                        if(vros.percorrerpersonagens(id).Vertente != 5) {
                        			ficha.cadastrarFicha(id);
                        		}
                        else {
                        	 Ficha v5 = new Ficha(0, 0, 0, 0, id);
                     		ficha.getfichas().add(v5);
                        }
                        stats.calcularstats(id);

                        int quantidade = stats.retornarStats(id).QA;

                        if (quantidade < 0) {
                            throw new IllegalArgumentException(
                                    "Quantidade de habilidades inválida."
                            );
                        }

                        System.out.println(
                                "Defina " + quantidade
                                + " habilidades ou perícias."
                        );

                        for (int l = 0; l < quantidade; l++) {

                        
                            do {

                                erro = false;

                                try {

                                    System.out.println(
                                            "1. Perícia\n"
                                            +"2. Habilidade"
                                    );

                                    int o =  Integer.parseInt(w.nextLine());

                                    if (o == 2) {

                                        habilidade.fazer_habilidade(id);

                                    }
                                    else if (o == 1) {

                                        pericia.cadastrarpericias(id);

                                    }
                                    else {

                                        throw new IllegalArgumentException(
                                                "Escolha 1 ou 2."
                                        );

                                    }

                                }
                                catch (IllegalArgumentException err) {

                                    System.out.println(
                                            "Erro: " + err.getMessage()
                                    );

                                    erro = true;

                                }
                                catch (NoSuchElementException err2) {

                                    System.out.println(
                                            "Erro: "
                                    );

                                    erro = true;

                                }

                            } while (false);

                        }

                    }

                    case 2 -> {

                        try {

                            System.out.println(
                                    "Escolha qual dado rolar e quanto(Exemplo: 2d20):"
                            );

                            String resposta = w.nextLine();

                            String[] partes = resposta.split("[dD]");

                            if (partes.length != 2) {
                                throw new IllegalArgumentException(
                                        "Formato inválido. Use xdx, inteiro, 'd', inteiro (exemplo;2d10)."
                                );
                            }

                            int quantidade = Integer.parseInt(partes[0]);

                            int lados = Integer.parseInt(partes[1]);

                            if (quantidade <= 0 || lados <= 0) {
                                throw new IllegalArgumentException(
                                        "Os valores devem ser positivos."
                                );
                            }

                            Pericia r = new Pericia(
                                    quantidade, 20, 1, ""
                            );

                            System.out.println(
                                    rolagem_g.rolarosdados(r, lados)
                            );

                        }
                        catch (NumberFormatException err) {

                            System.out.println(
                                    "Erro: digite números válidos."
                            );

                        }
                        catch (IllegalArgumentException err) {

                            System.out.println(
                                    "Erro: " + err.getMessage()
                            );

                        }

                    }

                    case 3 -> {

                       erro = true;

                        while (erro) {

                            erro = false;

                            try {

                                System.out.println("Digite o ID:");

                                id = Integer.parseInt(
                                        w.nextLine()
                                );

                                sessão.mostrarficha(id);

                            }
                            catch (NumberFormatException err) {

                                System.out.println(
                                        "Erro: o ID deve ser numérico."
                                );

                                erro = true;

                            }
                            catch (NullPointerException err) {

                                System.out.println(
                                        "Erro: personagem não encontrado."
                                );

                                erro = true;

                            }
                            catch (IllegalArgumentException err) {

                                System.out.println(
                                        "Erro: " + err.getMessage()
                                );

                                erro = true;

                            }

                        }

                    }

                    case 4 -> {

                       sessão.iniciarsessão();

                    }

                    case 0 -> {

                        System.out.println("volte sempre...");

                    }

                    default -> {

                        System.out.println(
                                "Opção inválida. Escolha novamente."
                        );

                    }

                }

            }
            catch (NumberFormatException err) {

                System.out.println(
                        "Erro: digite uma opção numérica."
                );

            }
            catch (IllegalArgumentException err) {

                System.out.println(
                        "Erro: " + err.getMessage()
                );

            }

        }

        w.close();

    }

}
