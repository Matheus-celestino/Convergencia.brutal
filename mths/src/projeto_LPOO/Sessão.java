package projeto_LPOO;
import java.util.Scanner;
public class Sessão {
boolean emsessão;
	
public Sessão(boolean emsessão) {
	this.emsessão = emsessão;
}

Personagem vros = new Personagem("", 0, 0);
Ficha ficha = new Ficha(0, 0, 0, 0, 0);
Stats stats = new Stats(0, 0, 0, 0, 0, vros, ficha);
Habilidade habilidade = new Habilidade("","",0);
Pericia pericia = new Pericia(0, 0, 0, "");

Rolagemd20 rolagem_20 = new Rolagemd20(pericia, 0);
Rolagem_geral rolagem = new Rolagem_geral(pericia, 0);

Scanner g = new Scanner(System.in);

public void iniciarsessão() {
	int escolha = 1;
	 try {

         System.out.println("Digite seu ID:");

         int Id = Integer.parseInt(g.nextLine());
         
         verificarperonagem(Id);
         
		while (escolha !=0) {
		         System.out.println(
		                 "1. mostrar ficha\n"
		                 + "2. fazer teste\n"
		                 + "0. Sair"
		         );
		       escolha = g.nextInt();
		       
		   switch (escolha) {
		   case 1 ->{
		         mostrarficha(Id);
		   		}
		   case 2 ->{
			   g.nextLine();
			   System.out.println("resultado:"+rolarpericia(Id));
		   }
		   }
		}

	 }
     
     catch (NumberFormatException err) {

         System.out.println(
                 "Erro: o ID deve ser numérico."
         );

     }
     catch (NullPointerException err) {

         System.out.println(
                 "Erro: personagem não encontrado."
         );

     }
     catch (IllegalArgumentException err) {

         System.out.println(
                 "Erro: " + err.getMessage()
         );

     }
  
}
	 
public String rolarpericia(int Id) {

System.out.println("digite a pericia a ser usada:");
String nomepericia = g.nextLine();
Pericia r = pericia.retornarpericia(Id, nomepericia);
Stats sbonus = stats.retornarStats(Id);
int bonus = sbonus.NP;

return rolagem_20.rolarosdados(r,bonus);
}
public void mostrarficha(int id) {

	Personagem j = vros.percorrerpersonagens(id);
	System.out.println("nome: " + j.Nome);
	System.out.println("Vertente: " + j.Vertente);
	
	Ficha k = ficha.retornarficha(id);
	System.out.println("corpo: " + k.getAtributo_C());
	System.out.println("mente: " + k.getAtributo_M());
	System.out.println("espiralma: " + k.getAtributo_E());
	System.out.println("vazio: " + k.getAtributo_V());
	
	Stats o = stats.retornarStats(id);
	System.out.println("HP:" + o.getHP());
	System.out.println("QA:" + o.getQA());
	System.out.println("NP:" + o.getNP());
	System.out.println("PE:" + o.getPE());
	
	System.out.println(pericia.retornartodasaspericias(id));
	System.out.println(habilidade.retornarhabilidade(id));
}
public void verificarperonagem(int id) {
	Personagem j = vros.percorrerpersonagens(id);
	j.getNome();
	}
}
