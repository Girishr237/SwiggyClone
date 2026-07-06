// Small client-side helpers. Server (servlets) still validates everything.

document.addEventListener('DOMContentLoaded', function () {

    // Confirm before removing a cart item
    document.querySelectorAll('.remove-link').forEach(function (link) {
        link.addEventListener('click', function (e) {
            if (!confirm('Remove this item from your cart?')) {
                e.preventDefault();
            }
        });
    });

    // Auto-hide alert banners after a few seconds
    document.querySelectorAll('.alert').forEach(function (alertBox) {
        setTimeout(function () {
            alertBox.style.transition = 'opacity 0.4s ease';
            alertBox.style.opacity = '0';
            setTimeout(function () { alertBox.style.display = 'none'; }, 400);
        }, 4000);
    });

    // Simple client-side check so users don't submit an empty checkout address
    var checkoutForm = document.getElementById('checkoutForm');
    if (checkoutForm) {
        checkoutForm.addEventListener('submit', function (e) {
            var address = document.getElementById('deliveryAddress');
            if (address && address.value.trim().length < 5) {
                e.preventDefault();
                alert('Please enter a valid delivery address.');
                address.focus();
            }
        });
    }
});

// ===================== PAYMENT (paydesk) =====================

// ----- Payment tab switching -----
function selectPayTab(tabEl, targetId) {
    document.querySelectorAll('.pay-tab').forEach(function (t) { t.classList.remove('active'); });
    tabEl.classList.add('active');

    document.querySelectorAll('.pay-panel').forEach(function (p) { p.style.display = 'none'; });
    document.getElementById(targetId).style.display = 'block';

    var methodMap = { 'pay-card': 'Card', 'pay-upi': 'UPI', 'pay-cod': 'Cash on Delivery' };
    document.getElementById('paymentMethod').value = methodMap[targetId];

    if (targetId === 'pay-upi') generateUpiQr();

    var btn = document.getElementById('placeOrderBtn');
    if (targetId === 'pay-upi' && !document.getElementById('upiConfirm').checked) {
        btn.disabled = true;
        btn.style.opacity = '0.5';
    } else {
        btn.disabled = false;
        btn.style.opacity = '1';
    }
}

function toggleUpiConfirm() {
    var confirmed = document.getElementById('upiConfirm').checked;
    var btn = document.getElementById('placeOrderBtn');
    btn.disabled = !confirmed;
    btn.style.opacity = confirmed ? '1' : '0.5';
}

function generateUpiQr() {
    var totalText = document.getElementById('placeOrderBtn').innerText;
    var amount = totalText.replace(/[^0-9]/g, '') || '0';
    var upiString = 'upi://pay?pa=swiggyclone@upi&pn=SwiggyClone&am=' + amount + '&cu=INR';
    var qrUrl = 'https://api.qrserver.com/v1/create-qr-code/?size=180x180&data=' + encodeURIComponent(upiString);
    document.getElementById('upiQr').src = qrUrl;
}

// ----- Card number / expiry formatting -----
function formatCardNumber(input) {
    let v = input.value.replace(/\D/g, '').substring(0, 16);
    input.value = v.replace(/(.{4})/g, '$1 ').trim();
}

function formatExpiry(input) {
    let v = input.value.replace(/\D/g, '').substring(0, 4);
    if (v.length >= 3) v = v.substring(0, 2) + '/' + v.substring(2);
    input.value = v;
}

// ----- Validate payment tab before submit -----
function validatePayment() {
    var methodField = document.getElementById('paymentMethod');
    if (!methodField) return true; // not on a page with the paydesk

    var method = methodField.value;

    if (method === 'Card') {
        var num = document.getElementById('cardNumber').value.replace(/\s/g, '');
        var exp = document.getElementById('cardExpiry').value;
        var cvv = document.getElementById('cardCvv').value;
        var name = document.getElementById('cardName').value;
        if (num.length !== 16 || !/^\d{16}$/.test(num)) { alert('Enter a valid 16-digit card number'); return false; }
        if (!/^\d{2}\/\d{2}$/.test(exp)) { alert('Enter expiry as MM/YY'); return false; }
        if (!/^\d{3}$/.test(cvv)) { alert('Enter a valid 3-digit CVV'); return false; }
        if (!name.trim()) { alert('Enter the name on the card'); return false; }
    } else if (method === 'UPI') {
        if (!document.getElementById('upiConfirm').checked) { alert("Please confirm the UPI payment first"); return false; }
    }
    return true;
}