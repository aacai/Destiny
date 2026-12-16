package zhiqiu.app.destiny

class JVMPlatform: Platform {
    override val name: String = "${System.getProperty("os.name")} Java ${System.getProperty("java.version")}"
}

actual fun getPlatform(): Platform = JVMPlatform()
