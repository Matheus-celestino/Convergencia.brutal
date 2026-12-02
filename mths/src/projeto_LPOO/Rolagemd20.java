package projeto_LPOO;
import java.util.Random;
public class Rolagemd20 extends Rolagem implements Rolar{
	Random r = new Random();
	
	
	public Rolagemd20 (Pericia pericia, int lados) {
		super(pericia, lados = 20);
	}
	
	@Override
	public String rolarosdados(Pericia pericia, int bonus) {
		int critico = 0;
		int falha_critica = 0;
		String retorno = "";
		int resultado = 0;
		
		for (int i=0; i<pericia.Maestria; i++) {
		
		resultado = r.nextInt(lados)+1;
		
		if (resultado > pericia.Margem || resultado == pericia.Margem) {
			critico++;
		}
		else if (resultado < 1 || resultado == 1) {
			falha_critica ++;
		};
		
		resultado += bonus;
		retorno += resultado +" ";
		}

		
		return "\n"+retorno + "\ncriticos:"+critico+"\nfalha critica:"+falha_critica+"\n";
	};
}
