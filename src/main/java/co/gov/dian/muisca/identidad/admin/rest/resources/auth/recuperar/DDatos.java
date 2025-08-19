package co.gov.dian.muisca.identidad.admin.rest.resources.auth.recuperar;

import java.util.List;

import co.gov.dian.muisca.arquitectura.general.to.IDTO;

public class DDatos implements IDTO {

	/**
	 * 
	 */
	private static final long serialVersionUID = -8389041974361627114L;

	private List<DMedioRecuperacion> mediosRecuperacion;
	
	
	public DDatos(List<DMedioRecuperacion> mediosRecuperacion) {
		super();
		this.mediosRecuperacion = mediosRecuperacion;
	}

	public List<DMedioRecuperacion> getMediosRecuperacion() {
		return mediosRecuperacion;
	}

	public void setMediosRecuperacion(List<DMedioRecuperacion> mediosRecuperacion) {
		this.mediosRecuperacion = mediosRecuperacion;
	}

	@Override
	public String toString() {
		String string= "DDatos [";
				if(this.mediosRecuperacion!=null)
					for(DMedioRecuperacion medio:this.mediosRecuperacion)
						string+=medio.toString();
				string+="]";
				return string;
	}
	
}
