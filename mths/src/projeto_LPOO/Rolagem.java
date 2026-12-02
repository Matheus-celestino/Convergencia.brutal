package projeto_LPOO;

public abstract class Rolagem implements Rolar {
Pericia pericia;
int lados;

public Rolagem (Pericia pericia, int lados) {
	this.pericia = pericia;
	this.lados = lados;
	}

}
