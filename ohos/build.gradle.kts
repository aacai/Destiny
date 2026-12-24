// 仅声明 ohosArm64 + Kuikly DSL 所需插件；不引入 compose 编译器插件
plugins {
    id("com.android.application") apply false
    id("com.android.library") apply false
    id("org.jetbrains.kotlin.multiplatform") apply false
    id("com.google.devtools.ksp") apply false
}
