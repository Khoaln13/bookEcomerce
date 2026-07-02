const params = new URLSearchParams(window.location.search);

const status = params.get("status");

const orderId = params.get("id");

const message = params.get("message");

document.getElementById("orderId").innerText = orderId ?? "-";

document.getElementById("orderBtn").href =
    "order.html?id=" + orderId;

if(status == "success"){

    document.getElementById("icon").innerHTML =
        "&#10004;";

    document.getElementById("icon").classList.add("success");

    document.getElementById("message").innerText =
        "Thanh toán thành công";

    document.getElementById("description").innerText =
        "Cảm ơn bạn đã mua hàng. Đơn hàng của bạn đã được ghi nhận.";

}
else{

    document.getElementById("icon").innerHTML =
        "&#10006;";

    document.getElementById("icon").classList.add("failed");

    document.getElementById("message").innerText =
        "Thanh toán thất bại: " + message;

    document.getElementById("description").innerText =
        "Giao dịch chưa được thực hiện hoặc đã bị hủy. Bạn có thể thử thanh toán lại.";

}