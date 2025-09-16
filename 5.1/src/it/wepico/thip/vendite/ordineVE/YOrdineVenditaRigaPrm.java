package it.wepico.thip.vendite.ordineVE;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.Vector;

import com.thera.thermfw.base.Q6Calc;
import com.thera.thermfw.base.Trace;
import com.thera.thermfw.common.BaseComponentsCollection;
import com.thera.thermfw.common.ErrorMessage;
import com.thera.thermfw.persist.Factory;
import com.thera.thermfw.persist.KeyHelper;
import com.thera.thermfw.persist.PersistentObject;
import com.thera.thermfw.type.DateType;
import com.thera.thermfw.type.DecimalType;

import it.thera.thip.base.azienda.Azienda;
import it.thera.thip.base.cliente.ClienteVendita;
import it.thera.thip.base.comuniVenAcq.CondizioniDiVenditaParams;
import it.thera.thip.vendite.generaleVE.CondizioniDiVendita;
import it.thera.thip.vendite.generaleVE.RicercaCondizioniDiVendita;
import it.thera.thip.vendite.ordineVE.OrdineVendita;
import it.thera.thip.vendite.ordineVE.OrdineVenditaRigaPrm;

/**
 * <p></p>
 *
 * <p>
 * Company: Softre Solutions<br>
 * Author: Daniele Signoroni<br>
 * Date: 16/09/2025
 * </p>
 */

/*
 * Revisions:
 * Number   Date        Owner    Description
 * 71XXX    16/09/2025  DSSOF3   Prima stesura
 */

public class YOrdineVenditaRigaPrm extends OrdineVenditaRigaPrm {

	public static final String YW_0000001 = "YW_0000001";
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
		OrdineVendita testata = (OrdineVendita) getTestata();
		if(isForzaPrzLstAlt()) {
			BigDecimal[] prezzoListinoListinoAlternativo = recuperaPrezzoListinoListnoAlternativo(testata,true);
			if(prezzoListinoListinoAlternativo != null && prezzoListinoListinoAlternativo[0] != null && prezzoListinoListinoAlternativo[1] != null) {
				BigDecimal prezzoListinoAlternativo = prezzoListinoListinoAlternativo[1];
				setPrezzo(prezzoListinoAlternativo);
			}
		}
		return super.save();
	}

	protected ErrorMessage controllaPrezzi() {
		ErrorMessage em = null;
		OrdineVendita testata = (OrdineVendita) getTestata();
		if(!isOnDB() 
				&& testata.getCliente().getListinoAlternativo() != null) {
			try {
				BigDecimal[] prezzoListinoListinoAlternativo = recuperaPrezzoListinoListnoAlternativo(testata,true);
				if(prezzoListinoListinoAlternativo != null && prezzoListinoListinoAlternativo[0] != null && prezzoListinoListinoAlternativo[1] != null) {
					BigDecimal prezzoListino = prezzoListinoListinoAlternativo[0];
					BigDecimal prezzoListinoAlternativo = prezzoListinoListinoAlternativo[1];
					if(getPrezzo().compareTo(prezzoListinoAlternativo) == 0) {
						return em;
					}else if(prezzoListinoAlternativo.compareTo(prezzoListino) < 0){
						//..Segnalazione per forzare il prezzo su listino alternativo perche' piu' basso
						em = new ErrorMessage(YW_0000001,new String[] {prezzoListinoAlternativo.toString(),prezzoListino.toString()});
					}
				}
			} catch (SQLException e) {
				e.printStackTrace(Trace.excStream);
			}
		}
		return em;
	}

	public BigDecimal[] recuperaPrezzoListinoListnoAlternativo(OrdineVendita testata, boolean alNettoSconti) throws SQLException {
		BigDecimal[] prezzi = new BigDecimal[2];
		CondizioniDiVendita condVen = null;
		String versione = "1";
		if (this.getIdVersioneRcs()!=null){
			versione = this.getIdVersioneRcs().toString();
		}
		String numeroImballo=null;
		if (this.getNumeroImballo()!=null){
			numeroImballo = this.getNumeroImballo().toString();
		}
		// fine fix 11156
		DecimalType decType = new DecimalType();
		DateType dateType = new DateType();

		// fix 11766 >
		if (getQtaInUMRif() != null) {
			//decType.setScale(getQtaInUMRif().scale());//Fix 39402
			decType.setScale(Q6Calc.get().scale(2));//Fix 39402
		}
		String qtaVendita = decType.objectToString(getQtaInUMRif());

		if (getQtaInUMPrmMag() != null) {
			//decType.setScale(getQtaInUMPrmMag().scale());//Fix 39402
			decType.setScale(Q6Calc.get().scale(2));//Fix 39402
		}
		String qtaMagazzino = decType.objectToString(getQtaInUMPrmMag());

		if (getPrcScontoIntestatario() != null) {
			decType.setScale(getPrcScontoIntestatario().scale());
		}
		String prcScontoIntestatario = decType.objectToString(getPrcScontoIntestatario());

		if (getPrcScontoModalita() != null) {
			decType.setScale(getPrcScontoModalita().scale());
		}
		String prcScontoModalita = decType.objectToString(getPrcScontoModalita());

		// Fix 13211 inzio
		if (getQtaInUMSecMag() != null) {
			//decType.setScale(getQtaInUMRif().scale());//Fix 39402
			decType.setScale(Q6Calc.get().scale(2));//Fix 39402
		}
		String qtaSecMag = decType.objectToString(getQtaInUMSecMag());
		// Fix 13211 fine

		//Fix 24273 inizio
		/*condVen = RicercaCondizioniDiVendita.getCondizioniVendita(
					getIdListino(), testata.getIdCliente(), getIdArticolo(), getIdEsternoConfig(),
					getIdUMRif(), qtaVendita, qtaMagazzino, testata.getIdModPagamento(), dateType.objectToString(testata.getDataDocumento()), dateType.objectToString(getDataConsegnaConfermata()), 
					getIdAgente(), getIdSubagente(), getIdUMPrm(), testata.getIdValuta(), String.valueOf(testata.getRifDataPerPrezzoSconti()),
					prcScontoIntestatario, prcScontoModalita, testata.getIdSconto(),
					versione, numeroImballo,
	        getIdUMSec(), qtaSecMag // Fix 13211
			);*/

		CondizioniDiVenditaParams condVenParams = (CondizioniDiVenditaParams)Factory.createObject(CondizioniDiVenditaParams.class); 
		condVenParams = condVenParams.impostaParamsCondizioniDiVendita(null,
				getIdAzienda(),
				getIdListino(),
				testata.getIdCliente(),
				getIdArticolo(),
				getIdEsternoConfig(),
				getIdUMRif(),
				qtaVendita,
				qtaMagazzino,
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
				qtaSecMag,
				testata.getIdDivisione() //Fix 33484
				, testata.getIdZona() //Fix 41247
				,testata.getIdCatVenCli()//Fix 43127
				); 
		impostaParamsCVPers(condVenParams);
		condVen = RicercaCondizioniDiVendita.getCondizioniVendita(condVenParams); //Fix 24273
		//Fix 24273 fine
		/*
			condVen = RicercaCondizioniDiVendita.getCondizioniVendita( // ...FIX02182
																		// - DZ
			getIdListino(), testata.getIdCliente(), getIdArticolo(), getIdEsternoConfig(), // ...FIX02182
																							// - DZ
			getIdUMRif(), decType.objectToString(getQtaInUMRif()), decType.objectToString(getQtaInUMPrmMag()), testata.getIdModPagamento(), dateType.objectToString(testata.getDataDocumento()), dateType.objectToString(getDataConsegnaConfermata()), getIdAgente(), getIdSubagente(), getIdUMPrm(), testata.getIdValuta(), String.valueOf(testata.getRifDataPerPrezzoSconti()), // Fix
																																																																																													// 9485
			decType.objectToString(testata.getPrcScontoIntestatario()), decType.objectToString(testata.getPrcScontoModalita()), testata.getIdSconto(),	//Fix 11533
	    // fix 11156
	    versione, numeroImballo
	    // fine fix 11156
			);
		 */
		// fix 11766 <


		// Fix 4856 - inizio
		BigDecimal prezzo = null;
		if (condVen != null)
		{
			prezzo = condVen.getPrezzo();
			// Fix 14487 Inizio
			if( getServizioListVendScaglione() == null && condVen.getListinoVenditaScaglione() != null){
				setServizioListVendScaglione(condVen.getListinoVenditaScaglione().getKey());
			}
			// Fix 14487 Fine
		}
		// Fix 4856 - fine

		// Fix 1596 - inizio
		//if (prezzo == null || prezzo.equals(new BigDecimal(0.0)))//40311
		if(prezzo != null) {
			if(alNettoSconti) {
				prezzi[0] = condVen.getPrezzoAlNettoSconti();
			}else {
				prezzi[0] = condVen.getPrezzo();
			}
		}
		// Cliente
		String chiaveCliente = KeyHelper.buildObjectKey(new String[] { Azienda.getAziendaCorrente(), getIdCliente() });
		ClienteVendita cliente = (ClienteVendita) ClienteVendita.elementWithKey(ClienteVendita.class, chiaveCliente, PersistentObject.NO_LOCK);

		// 11913 DM inizio
		if (cliente == null)
			return new BigDecimal[] {null,null};
		// 11913 DM fine

		// Listini
		String idListinoCliente = cliente.getIdListino();
		String idListinoAlternativo = cliente.getIdListinoAlternativo();

		// Verifica ricerca su listino alternativo
		if (idListinoCliente != null && idListinoAlternativo != null && idListinoCliente.equals(getIdListino()))
		{
			//Fix 24273 inizio
			/*condVen = RicercaCondizioniDiVendita.getCondizioniVendita( // ...FIX02182
																				// - DZ
					idListinoAlternativo, testata.getIdCliente(), getIdArticolo(), getIdEsternoConfig(), // ...FIX02182
																											// - DZ
					getIdUMRif(), decType.objectToString(getQtaInUMRif()), decType.objectToString(getQtaInUMPrmMag()), testata.getIdModPagamento(), dateType.objectToString(testata.getDataDocumento()), dateType.objectToString(getDataConsegnaConfermata()), getIdAgente(), getIdSubagente(), getIdUMPrm(), testata.getIdValuta(), String.valueOf(testata.getRifDataPerPrezzoSconti()), // Fix
	                                // fix 11156
	                                versione,numeroImballo,
	                                // fine fix 11156
	                                getIdUMSec(), qtaSecMag // Fix 13211
																																																																																															// 9485
					);*/
			condVenParams.setIdListinoParam(idListinoAlternativo);
			condVenParams.setPrcScontoIntestatarioParam(null);
			condVenParams.setPrcScontoModalitaParam(null); 	
			condVenParams.setIdScontoModalitaParam(null);
			condVen = RicercaCondizioniDiVendita.getCondizioniVendita(condVenParams);
			prezzo = condVen.getPrezzo();
			if(prezzo != null) {
				if(alNettoSconti) {
					prezzi[1] = condVen.getPrezzoAlNettoSconti();
				}else {
					prezzi[1] = condVen.getPrezzo();
				}
			}
		}
		return prezzi;
	}
}
