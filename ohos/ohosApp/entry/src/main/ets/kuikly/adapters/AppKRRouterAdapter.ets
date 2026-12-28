import { IKRRouterAdapter, KRJsonValue, KRRecord } from '@kuikly-open/render';
import { common } from '@kit.AbilityKit';
import { router } from '@kit.ArkUI';
import { hilog } from '@kit.PerformanceAnalysisKit';

const DOMAIN = 0x30;
const TAG = 'DestinyRouter';
const INDEX_URL = 'kuikly/pages/Index';

export class AppKRRouterAdapter implements IKRRouterAdapter {
  openPage(context: common.UIAbilityContext, pageName: string, pageData: KRRecord): void {
    this.pushPage(pageName, pageData);
  }

  openPageWithKRJson(context: common.UIAbilityContext, pageName: string, pageData: KRJsonValue): void {
    this.pushPage(pageName, pageData);
  }

  closePage(context: common.UIAbilityContext): void {
    router.back();
  }

  private pushPage(pageName: string, pageData: KRRecord | KRJsonValue): void {
    hilog.info(DOMAIN, TAG, 'openPage: %{public}s', pageName);
    router.pushUrl({
      url: INDEX_URL,
      params: { pageName: pageName, pageData: pageData },
    }, router.RouterMode.Standard, (err) => {
      if (err) {
        hilog.error(DOMAIN, TAG, 'pushUrl failed: %{public}d %{public}s', err.code, err.message);
      }
    });
  }
}
