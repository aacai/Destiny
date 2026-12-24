import { KRRenderNativeMode, Kuikly } from '@kuikly-open/render';
import globalNativeManager from '../MyNativeManager';
import { KuiklyViewDelegate } from '../KuiklyViewDelegate';

@Entry
@Component
struct Index {
  private kuiklyViewDelegate = new KuiklyViewDelegate();

  build() {
    Stack() {
      Kuikly({
        pageName: 'destiny_home',
        pageData: {},
        delegate: this.kuiklyViewDelegate,
        contextCode: '',
        executeMode: KRRenderNativeMode.Native,
        nativeManager: globalNativeManager,
      })
    }.expandSafeArea([SafeAreaType.KEYBOARD])
  }

  onPageShow(): void {
    this.kuiklyViewDelegate.pageDidAppear();
  }

  onPageHide(): void {
    this.kuiklyViewDelegate.pageDidDisappear();
  }
}
