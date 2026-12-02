package projeto_LPOO;
import java.util.ArrayList;
import java.util.Scanner;
public class Habilidade {
String descrição, tipo;
int Id;

public Habilidade(String tipo, String descrição, int Id) {
	this.tipo = tipo;
	this.descrição = descrição;
	this.Id = Id;
}

static ArrayList<Habilidade> habilidades = new ArrayList<Habilidade>();

public void fazer_habilidade(int id) {
	Scanner d = new Scanner(System.in);
	String Tipo ="";
	System.out.println("Descreva a sua habilidade:");
	String Descrição = d.nextLine();
	
	d.nextLine();
	
	System.out.println("Diga o tipo da habilidade:");
	Tipo = d.nextLine();
	
	
	Habilidade w = new Habilidade(Tipo, Descrição, id);
	habilidades.add(w);
};

public ArrayList<Habilidade> getHabilidades() {
	return habilidades;
}
public static void setHabilidades(ArrayList<Habilidade> habilidades) {
	Habilidade.habilidades = habilidades;
}
public String retornarhabilidade(int id) {
	String total = "";
	for (int i = 0;i<habilidades.size();i++) {
		if (id == habilidades.get(i).Id) {
			total  += "tipo:"+habilidades.get(i).tipo+"\n"+habilidades.get(i).descrição+"\n\n";
		}
	}
	return total;
}
}




