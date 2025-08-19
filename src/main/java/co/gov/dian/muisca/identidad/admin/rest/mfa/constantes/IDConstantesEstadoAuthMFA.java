package co.gov.dian.muisca.identidad.admin.rest.mfa.constantes;

public interface IDConstantesEstadoAuthMFA {
	
	//Estos valores corresponden al dominio 1706 en ARQ_VALORES_DOMINIO
	final static int EN_PROCESO = 1;
	final static int AUTENTICADO = 2;
	final static int AUTENTICACION_FALLIDA = 3;
	final static int VALIDACION_OTP_FALLIDA = 4;
	
}
