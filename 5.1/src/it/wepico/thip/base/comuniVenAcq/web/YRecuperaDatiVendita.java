package it.wepico.thip.base.comuniVenAcq.web;

import java.math.BigDecimal;

import javax.servlet.http.HttpServletRequest;

import com.thera.thermfw.persist.Factory;
import com.thera.thermfw.web.ServletEnvironment;

import it.thera.thip.base.azienda.Azienda;
import it.thera.thip.base.comuniVenAcq.CondizioniDiVenditaParams;
import it.thera.thip.base.comuniVenAcq.web.RecuperaDatiVendita;
import it.thera.thip.base.documenti.web.DocumentoDatiSessione;
import it.thera.thip.vendite.generaleVE.CondizioniDiVendita;
import it.thera.thip.vendite.generaleVE.RicercaCondizioniDiVendita;

/**
 *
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

public class YRecuperaDatiVendita extends RecuperaDatiVendita {

	private static final long serialVersionUID = 1L;

	@Override
	protected void modificaCondizioniDiVenditaPers(CondizioniDiVendita condVen, ServletEnvironment se)
			throws Exception {
		super.modificaCondizioniDiVenditaPers(condVen, se);
		boolean isForzaLstAlt = getStringParameter(se.getRequest(), "ForzaRecuperoPrezzoListinoAlternativo")
				 != null ? (getStringParameter(se.getRequest(), "ForzaRecuperoPrezzoListinoAlternativo").equals("Y") ? true : false) : false;
		if(condVen.getCliente() != null && condVen.getCliente().getListinoAlternativo() != null
				&& condVen.getPrezzo() != null) {
			BigDecimal prezzo = condVen.getPrezzoAlNettoSconti();
			CondizioniDiVenditaParams condVenParams = cdvParams(se);
			condVenParams.setIdListinoParam(condVen.getCliente().getIdListinoAlternativo());
			condVen = RicercaCondizioniDiVendita.getCondizioniVendita(condVenParams);
			if (condVen != null && !isForzaLstAlt) {
				BigDecimal prezzoListinoAlternativo = condVen.getPrezzoAlNettoSconti();
				if(prezzoListinoAlternativo != null && prezzoListinoAlternativo.compareTo(prezzo) < 0) {
					YCondizioniDiVenditaWeb cdaw = (YCondizioniDiVenditaWeb) se.getRequest().getAttribute("DATI_VENDITA_WEB");
					cdaw.setAvvisaPrezzoListinoAlt(true);
				}
			}else if(condVen != null && isForzaLstAlt) {
				YCondizioniDiVenditaWeb cdaw = (YCondizioniDiVenditaWeb) se.getRequest().getAttribute("DATI_VENDITA_WEB");
				cdaw.setCondizioniDiVendita(condVen);
			}
		}
	}

	public CondizioniDiVenditaParams cdvParams(ServletEnvironment se) {
		HttpServletRequest req = se.getRequest();
		String className = getStringParameter(req, "thClassName");

		String idListino = DocumentoDatiSessione.decriptaSeNecessario(className, "IdListinoPrezzi", getStringParameter(req, "IdListino"));
		String idCliente = getStringParameter(req, "IdCliente");
		String idArticolo = getStringParameter(req, "IdArticolo");    
		String idConfigurazione = getStringParameter(req, "IdConfigurazione");    
		String idUMVendita = getStringParameter(req, "IdUMVendita");    
		String qtaVendita = getStringParameter(req, "QuantVendita");    
		String qtaMagazzino = getStringParameter(req, "QuantMagazzino");    
		String idModPagamento = getStringParameter(req, "IdModPagamento");    
		String dtOrdine = getStringParameter(req, "DataOrdine");    
		String dtConsegna = getStringParameter(req, "DataConsegna");    
		String idAgente = DocumentoDatiSessione.decriptaSeNecessario(className, "IdAgente", getStringParameter(req, "IdAgente"));    
		String idSubagente = DocumentoDatiSessione.decriptaSeNecessario(className, "IdSubagente", getStringParameter(req, "IdSubagente"));    
		String idUMMagazzino = getStringParameter(req, "IdUMMagazzino");
		String idValuta = getStringParameter(req, "IdValuta");    
		String rifDataPrezzoSconti = getStringParameter(req, "RifDataPrezzoSconti");    
		String prcScontoIntestatario = DocumentoDatiSessione.decriptaSeNecessario(className, "PrcScontoIntestatario", getStringParameter(req, "PrcScontoIntestatario"));
		String prcScontoModalita = DocumentoDatiSessione.decriptaSeNecessario(className, "PrcScontoModalita", getStringParameter(req, "PrcScontoModalita"));
		String idScontoModalita = DocumentoDatiSessione.decriptaSeNecessario(className, "IdScontoModalita", getStringParameter(req, "IdScontoModalita"));
		String idVersione = getStringParameter(req, "IdVersione");    
		String numImballo = getStringParameter(req, "NumeroImballo");    
		String idUMSecMagazzino = getStringParameter(req, "IdUMSecMagazzino");
		String qtaSecMagazzino = getStringParameter(req, "QuantSecMagazzino");    
		String idDivisione = getStringParameter(req, "IdDivisione");//33484
		String idZona =getStringParameter(req, "IdZona");//Fix 41247
		String idCategoriaVendita = getStringParameter(req, "IdCategoriaVendita");//Fix 43127
		CondizioniDiVenditaParams condVenParams = (CondizioniDiVenditaParams)Factory.createObject(CondizioniDiVenditaParams.class);
		condVenParams = condVenParams.impostaParamsCondizioniDiVendita(se,
				Azienda.getAziendaCorrente(),
				idListino,
				idCliente,
				idArticolo,
				idConfigurazione,
				idUMVendita,
				qtaVendita,
				qtaMagazzino,
				idModPagamento,
				dtOrdine,
				dtConsegna,
				idAgente,
				idSubagente,
				idUMMagazzino,
				idValuta,
				rifDataPrezzoSconti,
				false,
				prcScontoIntestatario, 
				prcScontoModalita, 
				idScontoModalita,
				idVersione, 
				numImballo,
				idUMSecMagazzino, 
				qtaSecMagazzino,
				idDivisione // Fix 33484
				,idZona ,// Fix 41247
				idCategoriaVendita // Fix 43127
				); 
		impostaParamsCVPers(se, condVenParams);
		return condVenParams;
	}
}
