package com.example.nhoms8

import android.graphics.Matrix
import android.graphics.SurfaceTexture
import android.media.MediaPlayer
import android.net.Uri
import android.view.Surface
import android.view.TextureView
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.nhoms8.ui.theme.SpendlyTheme
import kotlinx.coroutines.delay
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Màn hình Splash Video khởi động Spendly (4 giây, nền trắng thuần #FFFFFF, logo ví 3D ở giữa).
 */
@Composable
fun SplashVideoScreen(
    onSplashFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Lưu callback mới nhất và kiểm tra chế độ xem trước (Preview) của Android Studio
    // Luôn giữ bản cập nhật mới nhất của onSplashFinished mà không làm khởi chạy lại các Effect
    val latestOnFinished by rememberUpdatedState(onSplashFinished)
    // Kiểm tra Composable có đang chạy trong chế độ Preview của Android Studio hay không
    val isInspectionMode = LocalInspectionMode.current

    // Ở chế độ Preview, bỏ qua MediaPlayer và hiển thị thẳng giao diện logo dự phòng
    if (isInspectionMode) {
        // Hiển thị logo Spendly tĩnh để Preview render ổn định không cần trình phát video
        SplashFallbackContent(modifier = modifier)
        // Thoát sớm để không khởi tạo TextureView hay MediaPlayer trong môi trường Preview
        return
    }

    // Khởi tạo ngữ cảnh, cờ hoàn tất một lần, trạng thái phát video và bộ giữ tài nguyên
    // Lấy Context Android hiện tại từ CompositionLocal
    val context = LocalContext.current
    // Cờ nguyên tử thread-safe đảm bảo bước kết thúc màn hình Splash chỉ chạy đúng 1 lần
    val finishedOnce = remember { AtomicBoolean(false) }
    // Cờ đánh dấu video đã render khung hình đầu tiên để bật hiển thị (alpha = 1f)
    var isVideoReady by remember { mutableStateOf(false) }
    // Cờ đánh dấu phát sinh lỗi phát video để tự động chuyển sang logo dự phòng
    var hasPlaybackError by remember { mutableStateOf(false) }

    // Bộ giữ 1 phần tử lưu tham chiếu MediaPlayer phục vụ dừng và giải phóng tài nguyên an toàn
    val mediaPlayerHolder = remember { arrayOfNulls<MediaPlayer>(1) }
    // Bộ giữ 1 phần tử lưu tham chiếu Surface gắn với TextureView để dọn dẹp khi hủy
    val surfaceHolder = remember { arrayOfNulls<Surface>(1) }

    /**
     * Đảm bảo callback kết thúc màn hình Splash chỉ được gọi đúng một lần.
     */
    fun finishOnce() {
        // Dùng compareAndSet để tránh gọi trùng callback khi video kết thúc gần thời điểm timeout
        if (finishedOnce.compareAndSet(false, true)) {
            // Đổi cờ từ false sang true thành công nên kích hoạt callback chuyển khỏi màn hình Splash
            latestOnFinished()
        }
    }

    // Timeout an toàn đảm bảo luôn điều hướng tiếp kể cả khi thiết bị không phát được video
    LaunchedEffect(Unit) {
        // Chờ tối đa 4.500ms (dư hơn thời lượng video 4 giây) làm mốc timeout dự phòng
        delay(4_500L)
        // Chủ động hoàn tất Splash nếu video bị kẹt hoặc không phát ra sự kiện kết thúc
        finishOnce()
    }

    // Giải phóng MediaPlayer và Surface khi màn hình Splash rời khỏi cây giao diện
    DisposableEffect(Unit) {
        // Thực thi dọn dẹp tài nguyên native ngay khi Composable bị gỡ bỏ khỏi Composition
        onDispose {
            // Bọc trong runCatching nhằm tránh ngoại lệ nếu MediaPlayer đang ở trạng thái chưa hợp lệ
            runCatching {
                // Kiểm tra và dọn dẹp thể hiện MediaPlayer đang lưu giữ (nếu có)
                mediaPlayerHolder[0]?.let { mp ->
                    // Dừng phát trước khi giải phóng nếu trình phát vẫn đang chạy
                    if (mp.isPlaying) {
                        mp.stop()
                    }
                    // Giải phóng toàn bộ bộ giải mã và tài nguyên hệ thống của MediaPlayer
                    mp.release()
                }
            }
            // Xóa tham chiếu MediaPlayer khỏi bộ giữ để tránh rò rỉ bộ nhớ
            mediaPlayerHolder[0] = null
            // Giải phóng an toàn đối tượng Surface đã tạo từ SurfaceTexture
            runCatching { surfaceHolder[0]?.release() }
            // Xóa tham chiếu Surface khỏi bộ giữ
            surfaceHolder[0] = null
        }
    }

    // Khung nền trắng toàn màn hình hiển thị video splash hoặc logo dự phòng khi gặp lỗi phát
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White),
        contentAlignment = Alignment.Center
    ) {
        // Nếu gặp lỗi phát video thì hiển thị logo dự phòng thay vì khung trống
        if (hasPlaybackError) {
            SplashFallbackContent()
        } else {
            // Nhúng TextureView để phát video splash, chỉ hiện rõ (alpha = 1f) khi khung hình đầu sẵn sàng
            AndroidView(
                modifier = Modifier
                    .fillMaxSize()
                    // Ẩn hoàn toàn cho đến khi khung đầu tiên vẽ xong để tránh nháy màn hình đen
                    .alpha(if (isVideoReady) 1f else 0f),
                factory = { ctx ->
                    // Tạo TextureView gốc Android làm bề mặt render khung hình video mượt trên Compose
                    TextureView(ctx).apply {
                        // Cho phép TextureView trong suốt để hòa khớp tự nhiên với nền trắng phía sau
                        isOpaque = false
                        // Lưu chiều rộng gốc (pixel) mới nhất của video từ MediaPlayer
                        var latestVideoWidth = 0
                        // Lưu chiều cao gốc (pixel) mới nhất của video từ MediaPlayer
                        var latestVideoHeight = 0

                        /**
                         * Tính và áp dụng ma trận co giãn tỷ lệ để video hiển thị vừa khung và căn giữa (fitCenter) trong TextureView.
                         */
                        fun applyFitCenterTransform(viewWidth: Int, viewHeight: Int) {
                            // Bỏ qua nếu kích thước view hoặc kích thước video chưa hợp lệ
                            if (viewWidth <= 0 || viewHeight <= 0 || latestVideoWidth <= 0 || latestVideoHeight <= 0) {
                                return
                            }
                            // So sánh tỷ lệ khung hình của view và video để tính hệ số co giãn giữ nguyên tỷ lệ
                            // Tính tỷ lệ khung hình (rộng / cao) của TextureView hiện tại
                            val viewAspect = viewWidth.toFloat() / viewHeight.toFloat()
                            // Tính tỷ lệ khung hình (rộng / cao) gốc của video splash
                            val videoAspect = latestVideoWidth.toFloat() / latestVideoHeight.toFloat()
                            // Chọn cặp hệ số (scaleX, scaleY) để video lọt gọn trong khung mà không bị méo
                            val (scaleX, scaleY) = if (videoAspect > viewAspect) {
                                // Video ngang hơn khung: giữ nguyên trục X (1f) và thu gọn trục Y theo tỷ số khung hình
                                1f to (viewAspect / videoAspect)
                            } else {
                                // Video cao hơn hoặc bằng khung: thu gọn trục X theo tỷ số khung hình và giữ nguyên trục Y (1f)
                                (videoAspect / viewAspect) to 1f
                            }
                            // Áp dụng ma trận co giãn quanh tâm TextureView
                            // Khởi tạo ma trận 2D đặt tâm co giãn tại chính giữa chiều rộng và chiều cao View
                            val matrix = Matrix().apply {
                                setScale(scaleX, scaleY, viewWidth / 2f, viewHeight / 2f)
                            }
                            // Gán ma trận biến đổi vào TextureView để hiển thị đúng chế độ fitCenter
                            setTransform(matrix)
                        }

                        // Lắng nghe vòng đời SurfaceTexture để khởi tạo, căn tỷ lệ và dọn dẹp trình phát video
                        surfaceTextureListener = object : TextureView.SurfaceTextureListener {
                            /**
                             * Khởi tạo Surface và MediaPlayer để nạp, cấu hình và phát bất đồng bộ video splash khi SurfaceTexture sẵn sàng.
                             */
                            override fun onSurfaceTextureAvailable(
                                surfaceTexture: SurfaceTexture,
                                width: Int,
                                height: Int
                            ) {
                                // Giải phóng Surface cũ (nếu có) và gắn Surface mới từ SurfaceTexture
                                // Hủy Surface cũ trước để tránh rò rỉ khi TextureView tạo lại bề mặt
                                runCatching { surfaceHolder[0]?.release() }
                                // Tạo Surface mới từ SurfaceTexture sẵn sàng của TextureView
                                val surface = Surface(surfaceTexture)
                                // Lưu Surface mới vào bộ giữ để dọn dẹp sau này
                                surfaceHolder[0] = surface

                                // Giải phóng MediaPlayer cũ và tạo trình phát mới trỏ tới tài nguyên raw/splash_screen
                                // Bảo đảm hủy sạch MediaPlayer trước đó (nếu còn tồn tại)
                                runCatching {
                                    mediaPlayerHolder[0]?.release()
                                }
                                // Tạo URI tài nguyên nội bộ trỏ thẳng tới tệp video R.raw.splash_screen
                                val videoUri = Uri.parse("android.resource://${ctx.packageName}/${R.raw.splash_screen}")
                                // Khởi tạo thể hiện MediaPlayer mới để phát video splash
                                val player = MediaPlayer()
                                // Lưu trình phát vào bộ giữ để quản lý theo vòng đời Composable
                                mediaPlayerHolder[0] = player

                                try {
                                    // Cấu hình nguồn video, bề mặt hiển thị, tắt âm thanh và không lặp lại
                                    // Gán nguồn video từ thư mục tài nguyên raw
                                    player.setDataSource(ctx, videoUri)
                                    // Liên kết bề mặt Surface của TextureView làm nơi vẽ khung hình video
                                    player.setSurface(surface)
                                    // Tắt chế độ lặp lại để video chỉ chạy đúng một lượt
                                    player.isLooping = false
                                    // Tắt âm lượng cả hai kênh trái/phải của video khởi động
                                    player.setVolume(0f, 0f)
                                    // Cập nhật ma trận fitCenter mỗi khi kích thước video được xác định
                                    player.setOnVideoSizeChangedListener { _, vWidth, vHeight ->
                                        // Cập nhật chiều rộng gốc của video khi bộ giải mã báo kích thước mới
                                        latestVideoWidth = vWidth
                                        // Cập nhật chiều cao gốc của video
                                        latestVideoHeight = vHeight
                                        // Tính và áp dụng lại ma trận fitCenter theo kích thước TextureView hiện tại
                                        applyFitCenterTransform(this@apply.width, this@apply.height)
                                    }
                                    // Bật hiển thị ngay khi MediaPlayer bắt đầu xuất khung hình đầu tiên
                                    player.setOnInfoListener { _, what, _ ->
                                        // Kiểm tra đúng sự kiện báo khung hình đầu tiên vừa bắt đầu hiển thị
                                        if (what == MediaPlayer.MEDIA_INFO_VIDEO_RENDERING_START) {
                                            // Đánh dấu video sẵn sàng để chuyển alpha của TextureView sang 1f
                                            isVideoReady = true
                                        }
                                        // Trả về false để hệ thống vẫn xử lý mặc định các mã thông tin khác
                                        false
                                    }
                                    // Bắt đầu phát video sau khi chuẩn bị xong dữ liệu bất đồng bộ
                                    player.setOnPreparedListener { mp ->
                                        // Lấy chiều rộng video thực tế từ MediaPlayer sau khi nạp xong metadata
                                        latestVideoWidth = mp.videoWidth
                                        // Lấy chiều cao video thực tế từ MediaPlayer
                                        latestVideoHeight = mp.videoHeight
                                        // Căn giữa và giữ đúng tỷ lệ khung hình trước khi phát khung đầu tiên
                                        applyFitCenterTransform(this@apply.width, this@apply.height)
                                        // Khởi chạy phát video splash
                                        mp.start()
                                    }
                                    // Điều hướng rời màn hình Splash ngay khi video phát xong
                                    player.setOnCompletionListener {
                                        // Gọi finishOnce() để chỉ điều hướng rời Splash đúng một lần
                                        finishOnce()
                                    }
                                    // Chuyển sang giao diện logo dự phòng nếu xảy ra lỗi phát video
                                    player.setOnErrorListener { _, _, _ ->
                                        // Bật cờ lỗi để giao diện chuyển sang SplashFallbackContent
                                        hasPlaybackError = true
                                        // Trả về true báo đã xử lý lỗi, ngăn MediaPlayer gọi tiếp onCompletionListener
                                        true
                                    }
                                    // Chuẩn bị giải mã video bất đồng bộ trên luồng nền để không làm khựng giao diện
                                    player.prepareAsync()
                                } catch (_: Throwable) {
                                    // Bắt mọi ngoại lệ khởi tạo MediaPlayer để fallback an toàn
                                    // Chuyển sang hiển thị logo dự phòng nếu không thể nạp hoặc chuẩn bị video
                                    hasPlaybackError = true
                                }
                            }

                            /**
                             * Cập nhật lại ma trận căn giữa tỷ lệ video khi kích thước SurfaceTexture thay đổi.
                             */
                            override fun onSurfaceTextureSizeChanged(
                                surfaceTexture: SurfaceTexture,
                                width: Int,
                                height: Int
                            ) {
                                // Tính toán và áp dụng lại tỷ lệ fitCenter theo kích thước bề mặt mới
                                applyFitCenterTransform(width, height)
                            }

                            /**
                             * Dừng và giải phóng tài nguyên MediaPlayer cùng Surface khi SurfaceTexture bị hủy.
                             */
                            override fun onSurfaceTextureDestroyed(surfaceTexture: SurfaceTexture): Boolean {
                                // Dừng phát và giải phóng an toàn MediaPlayer cùng Surface để tránh rò rỉ bộ nhớ
                                runCatching {
                                    // Lấy thể hiện MediaPlayer đang gắn với bề mặt này
                                    mediaPlayerHolder[0]?.let { mp ->
                                        // Dừng trình phát nếu vẫn đang chạy
                                        if (mp.isPlaying) {
                                            mp.stop()
                                        }
                                        // Giải phóng toàn bộ tài nguyên native của MediaPlayer
                                        mp.release()
                                    }
                                }
                                // Xóa tham chiếu MediaPlayer khỏi bộ giữ
                                mediaPlayerHolder[0] = null
                                // Giải phóng an toàn đối tượng Surface hiện tại
                                runCatching { surfaceHolder[0]?.release() }
                                // Xóa tham chiếu Surface khỏi bộ giữ
                                surfaceHolder[0] = null
                                // Trả về true để hệ thống tự giải phóng SurfaceTexture
                                return true
                            }

                            /**
                             * Đánh dấu video đã sẵn sàng hiển thị ngay khi có khung hình mới được cập nhật trong lúc đang phát.
                             */
                            override fun onSurfaceTextureUpdated(surfaceTexture: SurfaceTexture) {
                                // Dự phòng bật cờ sẵn sàng nếu sự kiện MEDIA_INFO_VIDEO_RENDERING_START chưa được gửi
                                if (!isVideoReady && mediaPlayerHolder[0]?.isPlaying == true) {
                                    // Cho phép hiển thị TextureView ngay khi xác nhận có khung hình mới đang phát
                                    isVideoReady = true
                                }
                            }
                        }
                    }
                }
            )
        }
    }
}

/**
 * Giao diện dự phòng hiển thị logo Spendly căn giữa trên nền trắng khi ở chế độ xem trước hoặc khi phát video lỗi.
 */
@Composable
private fun SplashFallbackContent(modifier: Modifier = Modifier) {
    // Khung nền trắng toàn màn hình căn giữa logo ứng dụng Spendly
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.spendly_app_logo),
            contentDescription = "Spendly Logo",
            contentScale = ContentScale.Fit,
            modifier = Modifier.size(150.dp)
        )
    }
}

/**
 * Bản xem trước giao diện dự phòng màn hình Splash nền trắng ở chế độ sáng.
 */
@Preview(
    name = "Splash Video Fallback · White",
    showBackground = true,
    showSystemUi = true
)
@Composable
private fun SplashVideoScreenPreview() {
    // Dựng bản xem trước giao diện dự phòng trong chủ đề sáng của Spendly
    SpendlyTheme(darkTheme = false) {
        SplashFallbackContent()
    }
}
