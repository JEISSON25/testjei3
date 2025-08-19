package co.gov.dian.muisca.identidad.admin.rest.mfa.helper;

import co.gov.dian.muisca.inventario.acciones.api.identidad.admin.general.otp.to.DAzureOtpConsumo;
import co.gov.dian.muisca.inventario.acciones.api.identidad.admin.general.otp.to.DAzureOtpGenerar;
import co.gov.dian.muisca.inventario.acciones.api.identidad.admin.general.otp.to.DAzureOtpUsuario;

public class DAuthMFAOTPUtils {

	public static DAzureOtpGenerar getModelOtpGenerar(String tipoAuth, String tipoDoc, String numDoc) {
		DAzureOtpUsuario otpUsuario = new DAzureOtpUsuario();
		otpUsuario.setIdentificacion(tipoDoc + "-" + numDoc);
		otpUsuario.setOrganizacion(tipoAuth);

		DAzureOtpGenerar otpGenerar = new DAzureOtpGenerar();
		otpGenerar.setUsuario(otpUsuario);
		otpGenerar.setTipo("CONSUMO");
		otpGenerar.setUnidad("M");
		otpGenerar.setDuracion(5);
		otpGenerar.setCanal("CORREO");
		otpGenerar.setUnicoUso(true);
		otpGenerar.setAsunto("OTP para login MFA");
		return otpGenerar;
	}

	public static DAzureOtpConsumo getModelOtpConsumo(String tipoDoc, String numDoc, String otp) {
		DAzureOtpUsuario otpUsuario = new DAzureOtpUsuario();
		otpUsuario.setIdentificacion(tipoDoc + "-" + numDoc);
		otpUsuario.setOrganizacion("1");

		DAzureOtpConsumo otpConsumo = new DAzureOtpConsumo();
		otpConsumo.setUsuario(otpUsuario);
		otpConsumo.setOtp(otp);
		return otpConsumo;
	}

	public static DAzureOtpConsumo getModelOtpConsumo(String tipoDoc, String numDoc, String organizacion, String otp) {
		DAzureOtpUsuario otpUsuario = new DAzureOtpUsuario();
		otpUsuario.setIdentificacion(tipoDoc + "-" + numDoc);
		otpUsuario.setOrganizacion(organizacion);

		DAzureOtpConsumo otpConsumo = new DAzureOtpConsumo();
		otpConsumo.setUsuario(otpUsuario);
		otpConsumo.setOtp(otp);
		return otpConsumo;
	}

}
