package projeto_LPOO;

public class senhaException extends Exception {
	private static final long serialVersionUID = 1L;
	public senhaException (String senha) {
		super("senha:"+senha+" invalida, digite uma de 4 digitos");
	}

}
