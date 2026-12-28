# BUG-002 — Guest Can Reach an Order Confirmation with an Empty Checkout

| Field | Details |
|---|---|
| Environment | QA — Chrome — reproduced 5 December 2026 |
| Severity | Low |
| Priority | Low |
| Preconditions | Open a new browser session. Do not log in. Use test payment details only. |
| Status | Reproduced: guest reaches an order confirmation for an empty checkout |

## Steps to reproduce

1. In a new browser session, add Blue Top to the cart without logging in.
2. Open the cart and click **Proceed To Checkout**. Observe the login-required message.
3. Open `https://automationexercise.com/checkout` directly in the same session.
4. Observe that the checkout has no product, no address, and a total of Rs. 0.
5. Click **Place Order**, enter dummy test payment details, and click **Pay and Confirm Order**.

## Actual result

The normal cart path shows a login-required message. Direct navigation bypasses that screen and opens an empty checkout. The guest can then reach `/payment` and `/payment_done/0`, which displays **ORDER PLACED! Congratulations! Your order has been confirmed!** No product appeared in the checkout, so this does not demonstrate a successful purchase of Blue Top.

## Expected result

The site should not display an order confirmation for a guest with an empty checkout. Whether viewing the empty checkout page itself should require login needs a separate product requirement.

## Evidence

Reproduced in a fresh Chrome browser session on 5 December 2026. [Empty checkout screenshot](evidence/BUG-002-empty-checkout.png) and [order confirmation screenshot](evidence/BUG-002-order-confirmation.png). The browser showed **Signup / Login** throughout. The observed confirmation was for an empty order (Rs. 0); server-side order creation was not verified.
