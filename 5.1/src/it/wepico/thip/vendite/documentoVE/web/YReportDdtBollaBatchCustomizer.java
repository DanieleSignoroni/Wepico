package it.wepico.thip.vendite.documentoVE.web;

import it.thera.thip.vendite.documentoVE.web.ReportDdtBollaBatchCustomizer;

/**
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

public class YReportDdtBollaBatchCustomizer extends ReportDdtBollaBatchCustomizer {

	@Override
	public String getCustomizationFileName() {
		return "it/wepico/thip/vendite/documentoVE/xml/YReportDdtBollaBatch.xml";
	}
}
