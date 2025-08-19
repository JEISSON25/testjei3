package co.gov.dian.muisca.identidad.admin.rest.resources.auth.recuperar;

import co.gov.dian.muisca.arquitectura.general.to.IDTO;

public class DMedioRecuperacion implements IDTO {

	/**
	 * 
	 */
	private static final long serialVersionUID = -8389041974361627114L;

	private String tipo;
	private String valor;
	
	
	public DMedioRecuperacion() {
		super();
	}

	public DMedioRecuperacion(String tipo, String valor) {
		super();
		this.tipo = tipo;
		this.valor = valor;
	}


	public String getTipo() {
		return tipo;
	}



	public void setTipo(String tipo) {
		this.tipo = tipo;
	}



	public String getValor() {
		return valor;
	}



	public void setValor(String valor) {
		this.valor = valor;
	}



	@Override
	public String toString() {
		return "DMedioRecuperacion [tipo=" + tipo + ", valor=" + valor + "]";
	}
	
}
