package co.gov.dian.muisca.identidad.admin.rest.resources.otp;

import org.restlet.representation.Representation;

import org.restlet.resource.Post;

public interface IDDatosOTPsResource {
	
	@Post
	public Representation crear(Representation representation) throws Exception;
	
	
	

}
