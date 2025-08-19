/**
 * 
 */
package co.gov.dian.muisca.identidad.admin.rest.cuentausuario.constantes;

import java.util.Locale;
import java.util.ResourceBundle;

/**
 * <p>
 * Title: Proyecto MUISCA
 * </p>
 * <p>
 * Company: DIAN
 * </p>
 * <p>
 * Description:
 * </p>
 * <p>
 * Copyright: Copyright (c) 2019
 * </p>
 * 13/11/2019
 * 
 * @author rsuarezc
 *
 */
public interface IDConstantesCuentaUsuario {

	static Locale lOC = new Locale("es", "CO");
	public static final ResourceBundle RESOURCE_BUNDLE_CUENTA_USUARIO = ResourceBundle
			.getBundle("co.gov.dian.muisca.identidad.rest.admin.cuentausuario.mensajes.idt_cuentausuario", lOC);

}
