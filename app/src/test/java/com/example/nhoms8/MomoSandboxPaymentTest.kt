package com.example.nhoms8

import com.example.nhoms8.data.bank.MockBankRepository
import com.example.nhoms8.data.bank.MomoReturnBus
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MomoSandboxPaymentTest {

    @After
    fun tearDown() {
        MomoReturnBus.consume()
    }

    @Test
    fun `parseMomoCreateResponse parses payUrl deeplink qrCodeUrl and order metadata`() {
        val rawJson = """
            {
              "success": true,
              "message": "Thành công.",
              "data": {
                "orderId": "MOMO_FUND_1797223284399_6BD9",
                "requestId": "MOMO_FUND_1797223284399_6BD9",
                "amountVnd": 50000,
                "fundAccount": "ACC_STORE_MAIN",
                "orderInfo": "Nạp quỹ Nhóm 08",
                "payUrl": "https://test-payment.momo.vn/v2/gateway/pay?t=ABC",
                "deeplink": "momo://app?action=payWithApp&sid=ABC",
                "qrCodeUrl": "momo://app?action=payWithApp&isScanQR=true&sid=ABC",
                "shortLink": "https://momo.vn/s/ABC",
                "resultCode": 0,
                "message": "Thành công."
              }
            }
        """.trimIndent()

        val parsed = MockBankRepository.parseMomoCreateResponse(rawJson)
        assertNotNull(parsed)
        assertEquals("MOMO_FUND_1797223284399_6BD9", parsed?.orderId)
        assertEquals(50_000L, parsed?.amountVnd)
        assertEquals("ACC_STORE_MAIN", parsed?.fundAccount)
        assertEquals("https://test-payment.momo.vn/v2/gateway/pay?t=ABC", parsed?.payUrl)
        assertEquals("momo://app?action=payWithApp&sid=ABC", parsed?.deeplink)
        assertEquals("momo://app?action=payWithApp&isScanQR=true&sid=ABC", parsed?.qrCodeUrl)
        assertEquals(0, parsed?.resultCode)
    }

    @Test
    fun `parseMomoCreateResponse returns null on failed or invalid payload`() {
        val failedJson = """{"success":false,"message":"Chữ ký không hợp lệ","data":null}"""
        assertNull(MockBankRepository.parseMomoCreateResponse(failedJson))
        assertNull(MockBankRepository.parseMomoCreateResponse("{broken-json"))
    }

    @Test
    fun `parseMomoOrderStatusResponse parses both pending and paid sandbox states`() {
        val pendingJson = """
            {
              "success": true,
              "paid": false,
              "status": "PENDING",
              "data": {
                "orderId": "MOMO_FUND_1001",
                "transId": "",
                "amountVnd": 100000,
                "fundAccount": "ACC_STORE_MAIN",
                "payType": "",
                "resultCode": 1000,
                "message": "Giao dịch đã được khởi tạo, chờ người dùng xác nhận thanh toán.",
                "creditedToFund": false
              }
            }
        """.trimIndent()

        val pending = MockBankRepository.parseMomoOrderStatusResponse(pendingJson)
        assertNotNull(pending)
        assertFalse(pending!!.paid)
        assertEquals("PENDING", pending.status)
        assertEquals(1000, pending.resultCode)
        assertFalse(pending.creditedToFund)

        val paidJson = """
            {
              "success": true,
              "paid": true,
              "status": "PAID",
              "data": {
                "orderId": "MOMO_FUND_1001",
                "transId": "4192837465",
                "amountVnd": 100000,
                "fundAccount": "ACC_STORE_MAIN",
                "payType": "qr",
                "resultCode": 0,
                "message": "Thành công.",
                "creditedToFund": true
              }
            }
        """.trimIndent()

        val paid = MockBankRepository.parseMomoOrderStatusResponse(paidJson)
        assertNotNull(paid)
        assertTrue(paid!!.paid)
        assertEquals("PAID", paid.status)
        assertEquals("4192837465", paid.transId)
        assertEquals(100_000L, paid.amountVnd)
        assertEquals(0, paid.resultCode)
        assertTrue(paid.creditedToFund)
    }

    @Test
    fun `createMomoPayment validates sandbox amount bounds before network call`() = runTest {
        val repo = MockBankRepository("https://example.ngrok-free.dev/")

        val tooSmall = repo.createMomoPayment(amountVnd = 500L, orderInfo = "Test nhỏ")
        assertTrue(tooSmall.isFailure)

        val tooLarge = repo.createMomoPayment(amountVnd = 60_000_000L, orderInfo = "Test quá hạn mức")
        assertTrue(tooLarge.isFailure)
    }

    @Test
    fun `checkMomoOrderStatus and simulateMomoIpn reject blank orderId`() = runTest {
        val repo = MockBankRepository("https://example.ngrok-free.dev/")
        assertTrue(repo.checkMomoOrderStatus("   ").isFailure)
        assertTrue(repo.simulateMomoIpn("").isFailure)
    }

    @Test
    fun `MomoReturnBus emits deep link payload and clears on consume`() {
        MomoReturnBus.consume()
        assertNull(MomoReturnBus.events.value)

        // Blank orderId bị bỏ qua
        MomoReturnBus.emit(orderId = "   ", resultCode = 0, transId = "123")
        assertNull(MomoReturnBus.events.value)

        // Hợp lệ
        MomoReturnBus.emit(orderId = "MOMO_FUND_999", resultCode = 0, transId = "987654")
        val event = MomoReturnBus.events.value
        assertNotNull(event)
        assertEquals("MOMO_FUND_999", event?.orderId)
        assertEquals(0, event?.resultCode)
        assertEquals("987654", event?.transId)

        MomoReturnBus.consume()
        assertNull(MomoReturnBus.events.value)
    }
}
