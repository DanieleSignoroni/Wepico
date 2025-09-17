package it.wepico.thip.vendite.offerteCliente;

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
import it.thera.thip.vendite.generaleVE.CondizioniDiVendita;
import it.thera.thip.vendite.generaleVE.RicercaCondizioniDiVendita;
import it.thera.thip.vendite.offerteCliente.OffertaCliente;
import it.thera.thip.vendite.offerteCliente.OffertaClienteRigaPrm;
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

public class YOffertaClienteRigaPrm extends OffertaClienteRigaPrm {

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
		OffertaCliente testata = (OffertaCliente) getTestata();
		CondizioniDiVendita condVen = recuperaCondizioniVenditaListino(testata,testata.getCliente().getListinoAlternativo());
		if(condVen != null) {
			if (condVen != null)
			{
				setListinoPrezzi(condVen.getListinoVendita());
				//Fix 18341 inizio
				if (condVen.getListinoVenditaScaglione() != null &&
						condVen.getListinoVenditaScaglione().getListinoVenditaRiga() != null &&
						condVen.getListinoVenditaScaglione().getListinoVenditaRiga().getAssoggettamentoIVA() != null)
					this.setIdAssogIVA(condVen.getListinoVenditaScaglione().getListinoVenditaRiga().getAssoggettamentoIVA().getIdAssoggettamentoIVA());
				//Fix 18341 fine
				setProvvigione2Agente(condVen.getProvvigioneAgente2());
				setProvvigione2Subagente(condVen.getProvvigioneSubagente2());
				setScontoArticolo1(condVen.getScontoArticolo1());
				setScontoArticolo2(condVen.getScontoArticolo2());
				setMaggiorazione(condVen.getMaggiorazione());
				setPrezzo(condVen.getPrezzo());
				setPrezzoExtra(condVen.getPrezzoExtra());
				setPrezzoListino(condVen.getPrezzo());
				setPrezzoExtraListino(condVen.getPrezzoExtra());
				setSconto(condVen.getSconto());
				setRiferimentoUMPrezzo(condVen.getUMPrezzo());
				setProvenienzaPrezzo(condVen.getTipoTestata());

				setTipoRigaListino(condVen.getTipologiaRiga());

				if (condVen.getAzzeraScontiCliFor())
				{
					setPrcScontoIntestatario(new BigDecimal("0"));
					setPrcScontoModalita(new BigDecimal("0"));
					setScontoModalita(null);
				}
				setQuantitaMinListino(condVen.getQuantitaMin());
			}
		}
	}

	protected ErrorMessage controllaPrezzi() {
		ErrorMessage em = null;
		OffertaCliente testata = (OffertaCliente) getTestata();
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

	public CondizioniDiVendita recuperaCondizioniVenditaListino(OffertaCliente testata, Listino listino) throws SQLException {
		CondizioniDiVendita condVen = null;
		DecimalType decType = new DecimalType();
		DateType dateType = new DateType();
		String versione = "1";
		if (this.getIdVersioneRcs()!=null){
			versione = this.getIdVersioneRcs().toString();
		}

		String numeroImballo=null;
		if (this.getNumeroImballo()!=null){
			numeroImballo = this.getNumeroImballo().toString();
		}

		if (getPrcScontoIntestatario() != null) {
			decType.setScale(getPrcScontoIntestatario().scale());
		}
		String prcScontoIntestatario = decType.objectToString(getPrcScontoIntestatario());

		if (getPrcScontoModalita() != null) {
			decType.setScale(getPrcScontoModalita().scale());
		}
		String prcScontoModalita = decType.objectToString(getPrcScontoModalita());

		CondizioniDiVenditaParams condVenParams = (CondizioniDiVenditaParams)Factory.createObject(CondizioniDiVenditaParams.class);
		condVenParams = condVenParams.impostaParamsCondizioniDiVendita(null,
				getIdAzienda(),
				listino.getIdListino(),
				testata.getIdCliente(),
				getIdArticolo(),    		
				getIdEsternoConfig(),
				getIdUMRif(),
				decType.objectToString(getQtaInUMRif()),
				decType.objectToString(getQtaInUMPrmMag()),
				testata.getIdModPagamento(),
				dateType.objectToString(testata.getDataDocumento()),
				dateType.objectToString(getDataConsegnaConfermata()),
				getIdAgente(),
				getIdSubagente(),
				getIdUMPrm(),
				testata.getIdValuta(),
				String.valueOf(testata.getRifDataPerPrezzoSconti()),
				false,
				prcScontoIntestatario, 
				prcScontoModalita, 
				testata.getIdSconto(),
				versione, 
				numeroImballo,
				getIdUMSec(), 
				decType.objectToString(getQtaInUMSecMag())
				); 
		condVenParams.setIdDivisioneParam(testata.getIdDivisione());//Fix 33484
		condVenParams.setIdZona(testata.getIdZona());//Fix 41247
		condVenParams.setIdCategoriaVendita(testata.getIdCategoriaVenditaCliente());//Fix 43127
		impostaParamsCVPers(condVenParams);
		condVen = RicercaCondizioniDiVendita.getCondizioniVendita(condVenParams); //Fix 24273
		return condVen;
	}
}
