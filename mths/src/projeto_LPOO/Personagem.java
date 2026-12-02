package projeto_LPOO;
import java.util.ArrayList;
import java.util.Scanner;
public class Personagem  {
Scanner t = new Scanner(System.in);
String Nome;
int Vertente, Id;
public Personagem(String Nome, int Vertente, int Id) {
	this.Nome = Nome;
	this.Vertente = Vertente;
	this.Id = Id;
}

static ArrayList<Personagem> Per = new ArrayList<Personagem>();
public void cadastrarPersonagem(int id){
	
	System.out.println("Digite nome;");
	String nome = t.nextLine();
	System.out.println("Digite vertente;");
	int vertente = t.nextInt();
	
	Personagem c = new Personagem(nome, vertente, id);
	Per.add(c);
}
public Personagem percorrerpersonagens(int id) {
	Personagem p = null;

	for (int i=0; i<Per.size();i++) {
		if (id == Per.get(i).Id) {
			p = Per.get(i);
			
			}	
		}
	return p;
}

public ArrayList<Personagem> getPer() {
	return Per;
}
public void setPer(ArrayList<Personagem> per) {
	Per = per;
}
public String toString(int id) {
 return ""+id;	
}
public int getVertente() {
	return Vertente;
}
public String getNome() {
	return Nome;
}
public void setVertente(int Vertente) {
	this.Vertente = Vertente;
}
public void setNome(String Nome) {
	this.Nome = Nome;
}
	
}



