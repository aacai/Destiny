import { IKRLogAdapter } from '@kuikly-open/render';
import { hilog } from '@kit.PerformanceAnalysisKit';

export class AppKRLogAdapter implements IKRLogAdapter {
  log(level: number, tag: string, msg: string): void {
    hilog.info(0x0000, tag, '%{public}s', msg);
  }
}
