import { IKRLogAdapter } from '@kuikly-open/render';
import { hilog } from '@kit.PerformanceAnalysisKit';

const DOMAIN = 0x0000;

export class AppKRLogAdapter implements IKRLogAdapter {
  d(tag: string, msg: string): void {
    hilog.debug(DOMAIN, tag, '%{public}s', msg);
  }

  i(tag: string, msg: string): void {
    hilog.info(DOMAIN, tag, '%{public}s', msg);
  }

  e(tag: string, msg: string): void {
    hilog.error(DOMAIN, tag, '%{public}s', msg);
  }
}
