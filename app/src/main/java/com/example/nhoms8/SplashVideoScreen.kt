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
    val latestOnFinished by rememberUpdatedState(onSplashFinished)
    val isInspectionMode = LocalInspectionMode.current

    // Ở chế độ Preview, bỏ qua MediaPlayer và hiển thị thẳng giao diện logo dự phòng
    if (isInspectionMode) {
        SplashFallbackContent(modifier = modifier)
        return
    }

    // Khởi tạo ngữ cảnh, cờ hoàn tất một lần, trạng thái phát video và bộ giữ tài nguyên
    val context = LocalContext.current
    val finishedOnce = remember { AtomicBoolean(false) }
    var isVideoReady by remember { mutableStateOf(false) }
    var hasPlaybackError by remember { mutableStateOf(false) }

    val mediaPlayerHolder = remember { arrayOfNulls<MediaPlayer>(1) }
    val surfaceHolder = remember { arrayOfNulls<Surface>(1) }

    /**
     * Đảm bảo callback kết thúc màn hình Splash chỉ được gọi đúng một lần.
     */
    fun finishOnce() {
        // Dùng compareAndSet để tránh gọi trùng callback khi video kết thúc gần thời điểm timeout
        if (finishedOnce.compareAndSet(false, true)) {
            latestOnFinished()
        }
    }

    // Timeout an toàn đảm bảo luôn điều hướng tiếp kể cả khi thiết bị không phát được video
    LaunchedEffect(Unit) {
        delay(4_500L)
        finishOnce()
    }

    // Giải phóng MediaPlayer và Surface khi màn hình Splash rời khỏi cây giao diện
    DisposableEffect(Unit) {
        onDispose {
            runCatching {
                mediaPlayerHolder[0]?.let { mp ->
                    if (mp.isPlaying) {
                        mp.stop()
                    }
                    mp.release()
                }
            }
            mediaPlayerHolder[0] = null
            runCatching { surfaceHolder[0]?.release() }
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
        if (hasPlaybackError) {
            SplashFallbackContent()
        } else {
            // Nhúng TextureView để phát video splash, chỉ hiện rõ (alpha = 1f) khi khung hình đầu sẵn sàng
            AndroidView(
                modifier = Modifier
                    .fillMaxSize()
                    .alpha(if (isVideoReady) 1f else 0f),
                factory = { ctx ->
                    TextureView(ctx).apply {
                        isOpaque = false
                        var latestVideoWidth = 0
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
                            val viewAspect = viewWidth.toFloat() / viewHeight.toFloat()
                            val videoAspect = latestVideoWidth.toFloat() / latestVideoHeight.toFloat()
                            val (scaleX, scaleY) = if (videoAspect > viewAspect) {
                                1f to (viewAspect / videoAspect)
                            } else {
                                (videoAspect / viewAspect) to 1f
                            }
                            // Áp dụng ma trận co giãn quanh tâm TextureView
                            val matrix = Matrix().apply {
                                setScale(scaleX, scaleY, viewWidth / 2f, viewHeight / 2f)
                            }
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
                                runCatching { surfaceHolder[0]?.release() }
                                val surface = Surface(surfaceTexture)
                                surfaceHolder[0] = surface

                                // Giải phóng MediaPlayer cũ và tạo trình phát mới trỏ tới tài nguyên raw/splash_screen
                                runCatching {
                                    mediaPlayerHolder[0]?.release()
                                }
                                val videoUri = Uri.parse("android.resource://${ctx.packageName}/${R.raw.splash_screen}")
                                val player = MediaPlayer()
                                mediaPlayerHolder[0] = player

                                try {
                                    // Cấu hình nguồn video, bề mặt hiển thị, tắt âm thanh và không lặp lại
                                    player.setDataSource(ctx, videoUri)
                                    player.setSurface(surface)
                                    player.isLooping = false
                                    player.setVolume(0f, 0f)
                                    // Cập nhật ma trận fitCenter mỗi khi kích thước video được xác định
                                    player.setOnVideoSizeChangedListener { _, vWidth, vHeight ->
                                        latestVideoWidth = vWidth
                                        latestVideoHeight = vHeight
                                        applyFitCenterTransform(this@apply.width, this@apply.height)
                                    }
                                    // Bật hiển thị ngay khi MediaPlayer bắt đầu xuất khung hình đầu tiên
                                    player.setOnInfoListener { _, what, _ ->
                                        if (what == MediaPlayer.MEDIA_INFO_VIDEO_RENDERING_START) {
                                            isVideoReady = true
                                        }
                                        false
                                    }
                                    // Bắt đầu phát video sau khi chuẩn bị xong dữ liệu bất đồng bộ
                                    player.setOnPreparedListener { mp ->
                                        latestVideoWidth = mp.videoWidth
                                        latestVideoHeight = mp.videoHeight
                                        applyFitCenterTransform(this@apply.width, this@apply.height)
                                        mp.start()
                                    }
                                    // Điều hướng rời màn hình Splash ngay khi video phát xong
                                    player.setOnCompletionListener {
                                        finishOnce()
                                    }
                                    // Chuyển sang giao diện logo dự phòng nếu xảy ra lỗi phát video
                                    player.setOnErrorListener { _, _, _ ->
                                        hasPlaybackError = true
                                        true
                                    }
                                    player.prepareAsync()
                                } catch (_: Throwable) {
                                    // Bắt mọi ngoại lệ khởi tạo MediaPlayer để fallback an toàn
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
                                    mediaPlayerHolder[0]?.let { mp ->
                                        if (mp.isPlaying) {
                                            mp.stop()
                                        }
                                        mp.release()
                                    }
                                }
                                mediaPlayerHolder[0] = null
                                runCatching { surfaceHolder[0]?.release() }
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
