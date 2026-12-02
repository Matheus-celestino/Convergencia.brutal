package projeto_LPOO;
import java.util.Random;

public class Rolagem_geral extends Rolagem implements Rolar{
	Random r = new Random();
	
	public Rolagem_geral (Pericia pericia, int lados) {
		super(pericia, lados);
	}
@Override 
public String rolarosdados(Pericia quantidade, int Lados) {
	int quantidadeint = quantidade.Maestria;
	int resultado = 0;
	String critico;
	String retorno = "";
	for(int i = 0; i<quantidadeint; i++) {
		critico = "não critico";
		resultado = r.nextInt(Lados)+1;
		if (resultado == Lados) {
			critico = "Critico!";
		}
		else if (resultado == 1){
			critico = "Falha critica!";
		}
		
		retorno += resultado+" "+ critico+"\n";
		}
	
	return "\n"+ retorno +"\n";
	}
}
