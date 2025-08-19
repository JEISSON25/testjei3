package co.gov.dian.muisca.identidad.admin.rest.resources.regapp;

import org.restlet.representation.Representation;
import org.restlet.resource.Get;
import org.restlet.resource.Put;

public interface AplicacionesResource {

	@Put
    Representation store(Representation rep) throws Exception;
	
	@Get
    Representation represent() throws Exception;
	

}
