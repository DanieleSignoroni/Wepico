package it.wepico.thip.vendite.documentoVE;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Vector;

import com.thera.thermfw.base.Trace;
import com.thera.thermfw.persist.CachedStatement;

import it.thera.thip.cs.ColonneFiltri;
import it.thera.thip.vendite.documentoVE.DocumentoVenRigaPrmTM;
import it.thera.thip.vendite.documentoVE.DocumentoVenditaTM;
import it.thera.thip.vendite.documentoVE.ReportDdtBollaBatch;

/**
 *
 * <p></p>
 *
 * <p>
 * Company: Softre Solutions<br>
 * Author: Daniele Signoroni<br>
 * Date: 10/09/2025
 * </p>
 */

/*
 * Revisions:
 * Number   Date        Owner    Description
 * 72XXX    10/09/2025  DSSOF3   Prima stesura
 */

public class YReportDdtBollaBatch extends ReportDdtBollaBatch {

	protected Integer iTotalePezzi;

	public Integer getTotalePezzi() {
		return iTotalePezzi;
	}

	public void setTotalePezzi(Integer iTotalePezzi) {
		this.iTotalePezzi = iTotalePezzi;
	}

	/**
	 * Se l'utente ha immesso i pezzi totali, devo controllare che la somma della quantita' delle righe dei documenti
	 * che il programma estrae (quelli selezionati) quadri con questo totale pezzi, altrimenti do' errore.
	 * @return
	 */
	@Override
	public boolean controlloValiditaDocPers() {
		boolean isValido = super.controlloValiditaDocPers();
		if(getTotalePezzi() != null && getTotalePezzi().compareTo(0) > 0) {
			String myWhere = costruisciWhere();
			myWhere = myWhere+ " AND " + DocumentoVenditaTM.TABLE_NAME + "." + DocumentoVenditaTM.STATO +" ='V' ";

			//sopra la where std, sia per un singolo doc che per massiva
			String select = "SELECT "
					+ " COALESCE(SUM(R.QTA_P_EVA_UM_PRM),0) + COALESCE(SUM(R.QTA_A_EVA_UM_PRM),0) AS TOTALE "
					+ "FROM "
					+ "	"+DocumentoVenRigaPrmTM.TABLE_NAME+" R "
					+ "INNER JOIN "+DocumentoVenditaTM.TABLE_NAME+" T "
					+ "ON "
					+ "	T.ID_AZIENDA = R.ID_AZIENDA "
					+ "	AND T.ID_ANNO_DOC = R.ID_ANNO_DOC "
					+ "	AND T.ID_NUMERO_DOC = R.ID_NUMERO_DOC ";
			select += myWhere;
			ResultSet rs = null;
			CachedStatement cs = null;
			try {
				cs = new CachedStatement(select);
				rs = cs.executeQuery();
				if(rs.next()) {
					Integer totPezzi = rs.getInt("TOTALE");
					if(totPezzi.compareTo(getTotalePezzi()) != 0) {
						isValido = false;
					}
				}
			}catch (Exception e) {
				e.printStackTrace(Trace.excStream);
			}finally {
				if(rs != null){
					try {
						rs.close();
					} catch (SQLException e) {
						e.printStackTrace(Trace.excStream);
					}
				}
			}
		}
		return isValido;
	}

	/**
	 * Aggiungere filtro su cliente destinatario.
	 */
	@SuppressWarnings({ "unchecked", "rawtypes" })
	@Override
	protected void riempiCondizioniFiltroPers(Vector condiz) {
		super.riempiCondizioniFiltroPers(condiz);
		ColonneFiltri cfPers1 = ColonneFiltri.creaColonnaFiltro("DocumentoVendita","ClienteDestinatario","ClienteVendita","RagioneSociale", true);
		condiz.add(cfPers1);
	}
}