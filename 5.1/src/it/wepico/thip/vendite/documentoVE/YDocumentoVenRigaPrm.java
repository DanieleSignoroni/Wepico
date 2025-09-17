package it.wepico.thip.vendite.documentoVE;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.Vector;

import com.thera.thermfw.base.Trace;
import com.thera.thermfw.common.BaseComponentsCollection;
import com.thera.thermfw.common.ErrorMessage;
import com.thera.thermfw.persist.Factory;
import com.thera.thermfw.type.DateType;
import com.thera.thermfw.type.DecimalType;

import it.thera.thip.base.comuniVenAcq.CondizioniDiVenditaParams;
import it.thera.thip.base.listini.Listino;
import it.thera.thip.vendite.documentoVE.DocumentoVenRigaPrm;
import it.thera.thip.vendite.documentoVE.DocumentoVendita;
import it.thera.thip.vendite.generaleVE.CondizioniDiVendita;
import it.thera.thip.vendite.generaleVE.RicercaCondizioniDiVendita;
import it.thera.thip.vendite.generaleVE.TipoReperimento;
import it.wepico.thip.vendite.ordineVE.YOrdineVenditaRigaPrm;

/**
 *
 * <p></p>
 *
 * <p>
 * Company: Softre Solutions<br>
 * Author: Daniele Signoroni<br>
 * Date: 17/09/2025
 * </p>
 */

/*
 * Revisions:
 * Number   Date        Owner    Description
 * 72124    17/09/2025  DSSOF3   Prima stesura
 */

public class YDocumentoVenRigaPrm extends DocumentoVenRigaPrm {

	protected boolean iForzaPrzLstAlt = false;

	public boolean isForzaPrzLstAlt() {
		return iForzaPrzLstAlt;
	}

	public void setForzaPrzLstAlt(boolean iForzaPrzLstAlt) {
		this.iForzaPrzLstAlt = iForzaPrzLstAlt;
	}

	@SuppressWarnings({ "rawtypes", "unchecked" })
	@Override
	public Vector checkAll(BaseComponentsCollection components) {
		Vector errors = super.checkAll(components);

		ErrorMessage emPrezzi = controllaPrezzi();
		if(emPrezzi != null)
			errors.add(emPrezzi);

		return errors;
	}

	@Override
	public int save() throws SQLException {
		if(isForzaPrzLstAlt()) {
			recuperaCondizioniVenditaListinoAlternativo();
		}
		return super.save();
	}

	protected void recuperaCondizioniVenditaListinoAlternativo() throws SQLException {
		DocumentoVendita testata = (DocumentoVendita) getTestata();
		CondizioniDiVendita condVen = recuperaCondizioniVenditaListino(testata,testata.getCliente().getListinoAlternativo());
		if(condVen != null) {
			if (condVen != null)
			{
				aggiornaDatiVendita(condVen);
			}
		}
	}

	protected ErrorMessage controllaPrezzi() {
		ErrorMessage em = null;
		DocumentoVendita testata = (DocumentoVendita) getTestata();
		if(!isOnDB() 
				&& testata.getCliente().getListinoAlternativo() != null) {
			try {
				CondizioniDiVendita cdvLstAlt = recuperaCondizioniVenditaListino(testata,testata.getCliente().getListinoAlternativo());
				if(cdvLstAlt != null) {
					BigDecimal prezzoListinoAlternativo = cdvLstAlt.getPrezzoAlNettoSconti();
					if(getPrezzo().compareTo(prezzoListinoAlternativo) == 0) {
						return em;
					}else if(prezzoListinoAlternativo.compareTo(getPrezzo()) < 0){
						//..Segnalazione per forzare il prezzo su listino alternativo perche' piu' basso
						em = new ErrorMessage(YOrdineVenditaRigaPrm.YW_0000001,new String[] {prezzoListinoAlternativo.toString(),getPrezzo().toString()});
					}
				}
			} catch (SQLException e) {
				e.printStackTrace(Trace.excStream);
			}
		}
		return em;
	}

	public CondizioniDiVendita recuperaCondizioniVenditaListino(DocumentoVendita testata, Listino listino) throws SQLException {
		DecimalType decType = new DecimalType();
		DateType dateType = new DateType();
		if(testata == null) return null; //Fix 33784
		String idcli = testata.getIdCliente();
		if(this.getReperimentoPrezzi()==TipoReperimento.CLIENTE_FATTURAZIONE || this.getReperimentoPrezzi()==TipoReperimento.DA_ORDINE_CLIENTE_FATTURAZIONE){
			idcli = this.getIdClienteFatturazione();
		}
		String versione = "1";
		if (this.getIdVersioneRcs()!=null){
			versione = this.getIdVersioneRcs().toString();
		}
		String numImballo=null;
		if (this.getNumeroImballo()!=null){
			numImballo = this.getNumeroImballo().toString();
		}
		CondizioniDiVenditaParams condVenParams = (CondizioniDiVenditaParams)Factory.createObject(CondizioniDiVenditaParams.class); 
		condVenParams = condVenParams.impostaParamsCondizioniDiVendita(null,
				getIdAzienda(),
				listino.getIdListino(),
				idcli,
				getIdArticolo(),
				getIdEsternoConfig(),
				getIdUMRif(),
				decType.objectToString(getServizioQta().getQuantitaInUMRif()),
				decType.objectToString(getServizioQta().getQuantitaInUMPrm()),
				testata.getIdModPagamento(),
				dateType.objectToString(testata.getDataDocumento()),
				dateType.objectToString(getDataConsegnaConfermata()),
				getIdAgente(),
				getIdAgenteSub(),
				getIdUMPrm(),
				testata.getIdValuta(),
				String.valueOf(testata.getRifDataPerPrezzoSconti()),
				false,
				decType.objectToString(testata.getPrcScontoIntestatario()), 
				decType.objectToString(testata.getPrcScontoModalita()), 
				testata.getIdSconto(),
				versione, 
				numImballo,
				getIdUMSec(),
				decType.objectToString(getServizioQta().getQuantitaInUMSec()),
				testata.getIdDivisione() //Fix 33484
				, testata.getIdZona(),//Fix 41247
				testata.getIdCatVenCli()//Fix 43127
				); 
		impostaParamsCVPers(condVenParams);
		condVen = RicercaCondizioniDiVendita.getCondizioniVendita(condVenParams); //Fix 24273
		return condVen;
	}
}
