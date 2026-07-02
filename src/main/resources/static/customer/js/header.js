

async function loadCartCount() {

    try {

		
        const response =
            await fetch("/api/cart/total-product");
			

        const data =
            await response.json();
			
			
        document.getElementById("cart-count")
            .innerText = data.totalProducts;

    } catch(error) {

        console.error(error);

    }

}

async function loadUser() {

    const response =
        await fetch('/api/auth/me');

    const user = await response.json();

    const menu =
        document.getElementById('user-menu');

    // chưa đăng nhập
    if(!user.isLogined) {
		
        menu.innerHTML = `
            <div class="action">
                <div class="action-icon">
                    <i class="fa-solid fa-user"></i>
                </div>

                <div class="action-link">
                    <a href="./signin.html">
                        <span>Đăng nhập</span>
                    </a>

                    <a href="./signup.html">  
						<span>Đăng ký</span>
                    </a>
                </div>
            </div>
        `;

    } else {
		// đã đăng nhập
		const avatar = user.avatar
		    ? `/UploadFiles${user.avatar}`
		    : '../images/user-default.jpg';

			menu.innerHTML = `
			<div class="user-dropdown">

			    <div class="user-trigger" id="userTrigger">

			        <img
			            src="${avatar}"
			            class="user-avatar">

			        <div class="user-info">
			            <span class="user-name">
			                ${user.name}
			            </span>

			            <i class="fa-solid fa-chevron-down user-arrow"></i>
			        </div>

			    </div>

			    <div class="user-menu" id="userMenu">

			        <a href="./profile.html" class="user-menu-item">
			            <i class="fa-solid fa-user"></i>
			            Hồ sơ cá nhân
			        </a>

			        <a href="./order.html" class="user-menu-item">
			            <i class="fa-solid fa-box"></i>
			            Đơn hàng
			        </a>

			        <a href="/logout" class="user-menu-item logout">
			            <i class="fa-solid fa-right-from-bracket"></i>
			            Đăng xuất
			        </a>

			    </div>

			</div>
			`;
			
			const trigger =
			    document.getElementById("userTrigger");

			const menuBox =
			    document.getElementById("userMenu");

			const arrow =
			    document.querySelector(".user-arrow");

			trigger.addEventListener("click", function(e){

			    e.stopPropagation();

			    menuBox.classList.toggle("show");
			    arrow.classList.toggle("rotate");

			});

			document.addEventListener("click", function(){

			    menuBox.classList.remove("show");
			    arrow.classList.remove("rotate");

			});
    }
}

