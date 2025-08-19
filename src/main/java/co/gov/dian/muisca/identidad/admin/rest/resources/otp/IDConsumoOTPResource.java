package co.gov.dian.muisca.identidad.admin.rest.resources.otp;

import org.restlet.representation.Representation;
import org.restlet.resource.Put;

public interface IDConsumoOTPResource {
	
	@Put
	public Representation consumo(Representation representation) throws Exception ;
	
}
