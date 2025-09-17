<%@page import="it.wepico.thip.base.comuniVenAcq.web.YCondizioniDiVenditaWeb"%>
<%@page import="it.thera.thip.base.comuniVenAcq.web.CondizioniDiVenditaWeb"%>
<%
CondizioniDiVenditaWeb condVen = (CondizioniDiVenditaWeb) request.getAttribute("DATI_VENDITA_WEB");
boolean isAvvisaPrezzoListinoAlt = false;
if (condVen instanceof YCondizioniDiVenditaWeb) {
	isAvvisaPrezzoListinoAlt = ((YCondizioniDiVenditaWeb) condVen).isAvvisaPrezzoListinoAlt();
%>
<script language="Javascript1.2">
	parent.document.forms[4].ForzaRecuperoPrezzoListinoAlternativo.value = '<%=isAvvisaPrezzoListinoAlt ? "Y" : "N"%>';
	<%
	if(isAvvisaPrezzoListinoAlt){
	%>
		parent.confirmRecuperaCdvListinoAlternativo();
	<%
	}
	%>
</script>
<%
}
%>