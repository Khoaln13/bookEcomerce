

async function loadLayout() {

	
    const header = await fetch('../components/header.html');
    document.getElementById('header').innerHTML =
        await header.text();

		await loadUser();
		loadCartCount();
		
    const footer = await fetch('../components/footer.html');
    document.getElementById('footer').innerHTML =
        await footer.text();
		
}

loadLayout();