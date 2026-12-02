package projeto_LPOO;
import java.util.ArrayList;
import java.util.Scanner;

public class Pericia {
int Maestria, Margem, Id;
String Nome;

public Pericia(int Maestria, int Margem, int Id, String Nome) {
	this.Maestria = Maestria;
	this.Margem = Margem;
	this.Id = Id;
	this.Nome = Nome;
}
static ArrayList<Pericia> Pericias = new ArrayList<Pericia>();

public void cadastrarpericias(int id) {
	Scanner y = new Scanner(System.in);
	System.out.println("de um nome a sua pericia:");
	String nome = y.nextLine();
	//try catch 
	System.out.println("de uma maestria a sua pericia:");
	int maestria = y.nextInt();
	System.out.println("de uma margem a sua pericia");
	int margem = y.nextInt();
	Pericia tal = new Pericia (maestria, margem, id, nome);
	Pericias.add(tal);
	};
public ArrayList<Pericia> getpericias(){
	return Pericias;
}
public Pericia retornarpericia(int id, String nome) {
	Pericia pericia = null;
	for (int i=0;i<Pericias.size();i++) {
		if (id == Pericias.get(i).Id && nome.equals(Pericias.get(i).Nome)) {
			pericia = Pericias.get(i);
		}
	}
	return pericia;
};
public String retornartodasaspericias(int id) {
	String pericia = "";
	for (int i=0;i<Pericias.size();i++) {
		if (id == Pericias.get(i).Id) {
			pericia += "\n"+Pericias.get(i).Nome+"\n"+"critico:"+Pericias.get(i).Margem+"\n"+"Maestria:"+Pericias.get(i).Maestria;
		}
	}
	return pericia;
};
}
