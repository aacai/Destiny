import { IKRRouterAdapter } from '@kuikly-open/render';

export class AppKRRouterAdapter implements IKRRouterAdapter {
  openPage(pageName: string, pageData?: Record<string, Object>): void {
    // 单页壳：如需多页跳转，在此注册路由并调用 router.pushUrl
    console.info(`openPage: ${pageName}`);
  }

  closePage(): void {
    // 单页壳
  }
}
