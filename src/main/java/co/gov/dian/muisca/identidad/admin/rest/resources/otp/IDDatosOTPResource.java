package co.gov.dian.muisca.identidad.admin.rest.resources.otp;

import org.restlet.representation.Representation;
import org.restlet.resource.Get;

public interface IDDatosOTPResource {
	
	
	
	
	@Get
	public Representation consultar() throws Exception;

}
