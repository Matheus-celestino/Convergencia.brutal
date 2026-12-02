package projeto_LPOO;
import java.util.ArrayList;
import java.util.Scanner;
public class Ficha {
	Scanner n = new Scanner(System.in);
	static ArrayList<Ficha> fichas = new ArrayList<Ficha>();
	
		int atributo_C, atributo_M, atributo_E, atributo_V, Id;
		
		public Ficha(int atributo_C, int atributo_M, int atributo_E, int atributo_V, int Id) {
			this.atributo_C = atributo_C;
			this.atributo_M = atributo_M;
			this.atributo_E = atributo_E;
			this.atributo_V = atributo_V;
			this.Id = Id;
		}
		
		public ArrayList<Ficha> getfichas(){
			return this.fichas;
		}
		
		public void cadastrarFicha(int id) {
			System.out.println("defina seus pontos de corpo:");
			int c = n.nextInt();
			System.out.println("defina seus pontos de mente:");
			int m = n.nextInt();
			System.out.println("defina seus pontos de espiralma:");
			int e = n.nextInt();
			System.out.println("defina seus pontos de vazio:");
			int v = n.nextInt();
			
			Ficha b = new Ficha(c, m, e, v, id);
			fichas.add(b);
		}
		public Ficha retornarficha(int id) {
			Ficha f = null;
			for (int i=0;i<fichas.size();i++) {
				if (id == fichas.get(i).Id) {
					f = fichas.get(i);
				}
			}
			return f;
			
		}
		public int getAtributo_C() {
			return atributo_C;
		}
		public void setAtributo_C(int atributo_C) {
			this.atributo_C = atributo_C;
		}
		public int getAtributo_M() {
			return atributo_M;
		}
		public void setAtributo_M(int atributo_M) {
			this.atributo_M = atributo_M;
		}
		public int getAtributo_E() {
			return atributo_E;
		}
		public void setAtributo_E(int atributo_E) {
			this.atributo_E = atributo_E;
		}
		public int getAtributo_V() {
			return atributo_V;
		}
		public void setAtributo_V(int atributo_V) {
			this.atributo_V = atributo_V;
		}
		public int getId() {
			return Id;
		}
		public void setId(int id) {
			Id = id;
		}
	
		
}



