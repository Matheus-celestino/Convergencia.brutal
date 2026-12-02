package projeto_LPOO;
import java.util.ArrayList;
import java.util.Scanner;
public class Stats  {
	
	int HP, QA, NP, PE, Id;
	Personagem personagem;
	Ficha vro;
	
	public Stats(int HP, int QA, int NP, int PE, int Id, Personagem personagem, Ficha vro) {
		this.HP = HP;
		this.QA = QA;
		this.NP = NP;
		this.PE = PE;
		this.Id = Id;
		this.personagem = personagem;
		this.vro = vro;
	}
	public ArrayList<Stats> getStats() {
		return stats;
	}

	public void setStats(ArrayList<Stats> stats) {
		this.stats = stats;
	}
	
	
	static ArrayList<Stats> stats = new ArrayList<Stats>();

	public void calcularstats(int idficha) {
		System.out.println("ID recebido: " + idficha);
	   
		Scanner t = new Scanner(System.in);
		Personagem o = personagem.percorrerpersonagens(idficha);
		Ficha l =  vro.retornarficha(idficha);
		
		if (o == null) {
	        System.out.println("Personagem não encontrado!");
	    }
		
		int v = o.getVertente();
		switch (v) {
		case 1 -> {
			HP = ((l.atributo_C) * (l.atributo_M) * (l.atributo_E));
			QA = Math.max(l.atributo_C ,l.atributo_E) - Math.min(l.atributo_C ,l.atributo_E);
			NP = l.atributo_M + l.atributo_E;
			PE = l.atributo_M * l.atributo_C;	

		}
		case 2 -> {
			HP = ((l.atributo_C) * (l.atributo_M) * (l.atributo_E));
			QA = l.atributo_M * l.atributo_C;
			NP = Math.max(l.atributo_C ,l.atributo_E) - Math.min(l.atributo_C ,l.atributo_E);
			PE = l.atributo_M + l.atributo_E;
		}
		case 3 -> {
			HP = ((l.atributo_C) * (l.atributo_M) * (l.atributo_E));
			QA = l.atributo_M + l.atributo_E;
			NP = l.atributo_M * l.atributo_C;
			PE = Math.max(l.atributo_C ,l.atributo_E) - Math.min(l.atributo_C ,l.atributo_E);	
		}
		case 4 ->{
			HP = ((l.atributo_C) * (l.atributo_M) * (l.atributo_E));
			QA = l.atributo_M + l.atributo_E;
			NP = Math.max(l.atributo_C ,l.atributo_E) - Math.min(l.atributo_C ,l.atributo_E);	
			PE = l.atributo_M * l.atributo_C;	
				
		}
		case 5 -> {
			System.out.println("defina HP:");
			HP = t.nextInt();
			System.out.println("defina QA:"); 
			QA = t.nextInt();
			System.out.println("defina NP:");
			NP = t.nextInt();
			System.out.println("defina PE:");
			PE = t.nextInt();		
			
		}
			}
		stats.add(new Stats(HP, QA, NP, PE, idficha, o, l));
	}
	
	public int getHP() {
		return HP;
	}
	public void setHP(int hP) {
		HP = hP;
	}
	public int getQA() {
		return QA;
	}
	public void setQA(int qA) {
		QA = qA;
	}
	public int getNP() {
		return NP;
	}
	public void setNP(int nP) {
		NP = nP;
	}
	public int getPE() {
		return PE;
	}
	public void setPE(int pE) {
		PE = pE;
	}
	public Stats retornarStats(int id) {
		Stats o = null;
		for(int p=0;p<stats.size();p++) {
			if (stats.get(p).Id == id) {
				o = stats.get(p);
			}
		}
		return o;
	}
}




