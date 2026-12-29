import {
  KRNativeRenderController,
  KRPageData,
  KRRenderNativeMode,
  KRRouterParams,
  Kuikly,
} from '@kuikly-open/render';
import { router } from '@kit.ArkUI';
import { hilog } from '@kit.PerformanceAnalysisKit';
import pasteboard from '@ohos.pasteboard';
import globalNativeManager from '../MyNativeManager';
import { KuiklyViewDelegate } from '../KuiklyViewDelegate';

const DEFAULT_PAGE = 'destiny_home';
const VALID_PAGES: string[] = [
  DEFAULT_PAGE,
  'destiny_bazi',
  'destiny_liuyao',
  'destiny_liuyao_view',
  'destiny_liuyao_edit',
  'destiny_xlr',
  'destiny_xlr_view',
  'destiny_xlr_edit',
  'destiny_meihua',
  'destiny_meihua_view',
  'destiny_meihua_edit',
  'destiny_qimen',
  'destiny_qimen_view',
  'destiny_qimen_edit',
  'destiny_house',
  'destiny_books',
  'destiny_yijing',
  'destiny_settings',
];

@Entry
@Component
struct Index {
  private kuiklyViewDelegate = new KuiklyViewDelegate();
  private kuiklyController: KRNativeRenderController | null = null;
  private pageName: string = DEFAULT_PAGE;
  private pageData: KRPageData = {};
  @State showKuikly: boolean = false;

  aboutToAppear(): void {
    const params = router.getParams() as Record<string, Object> | undefined;
    const requested = (params?.pageName as string) || DEFAULT_PAGE;
    this.pageName = VALID_PAGES.includes(requested) ? requested : DEFAULT_PAGE;
    this.pageData = KRRouterParams.resolvePageData(params);
    hilog.info(0x30, 'Destiny', 'Kuikly load pageName: %{public}s (requested %{public}s)',
      this.pageName, requested);
    this.showKuikly = true;
  }

  onBackPress(): boolean | void {
    return this.kuiklyController?.onBackPress();
  }

  onPageShow(): void {
    this.kuiklyViewDelegate.pageDidAppear();
  }

  onPageHide(): void {
    this.kuiklyViewDelegate.pageDidDisappear();
  }

  private showExceptionDialog(stack: string) {
    hilog.error(0x30, 'Destiny', 'Kuikly exception: %{public}s', stack);
    AlertDialog.show({
      title: '未捕获异常',
      message: stack,
      autoCancel: true,
      confirm: {
        value: '复制',
        style: DialogButtonStyle.HIGHLIGHT,
        action: () => {
          pasteboard.getSystemPasteboard().setData(
            pasteboard.createData(pasteboard.MIMETYPE_TEXT_PLAIN, stack)
          );
        }
      }
    });
  }

  build() {
    Stack({ alignContent: Alignment.TopStart }) {
      if (this.showKuikly) {
        Kuikly({
          pageName: this.pageName,
          pageData: this.pageData,
          delegate: this.kuiklyViewDelegate,
          executeMode: KRRenderNativeMode.Native,
          contextCode: '',
          useOhSharedPreferences: true,
          onControllerReadyCallback: (controller) => {
            this.kuiklyController = controller;
            controller.registerExceptionCallback((executeMode, stack) => {
              this.showExceptionDialog(stack);
            });
          },
          nativeManager: globalNativeManager,
        })
      }
    }
    .width('100%')
    .height('100%')
    .expandSafeArea([SafeAreaType.KEYBOARD]);
  }
}
