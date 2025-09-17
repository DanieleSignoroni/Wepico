function confirmRecuperaCdvListinoAlternativo(){
	if(window.confirm("Il prezzo sul listino alternativo e' piu basso del prezzo sul listino, si desidera recuperare il prezzo dal listino alternativo?'")){
		recuperaDatiVendita();
		document.forms[4].ForzaRecuperoPrezzoListinoAlternativo.value = 'N';
	}else{
		document.forms[4].ForzaRecuperoPrezzoListinoAlternativo.value = 'N';
	}
}