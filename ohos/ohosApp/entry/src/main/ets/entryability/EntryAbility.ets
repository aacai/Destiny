import { UIAbility } from '@kit.AbilityKit';
import { window } from '@kit.ArkUI';
import { KuiklyRenderAdapterManager } from '@kuikly-open/render';
import { AppKRLogAdapter } from '../kuikly/adapters/AppKRLogAdapter';
import { AppKRRouterAdapter } from '../kuikly/adapters/AppKRRouterAdapter';

export default class EntryAbility extends UIAbility {
  onCreate(): void {
    KuiklyRenderAdapterManager.krLogAdapter = new AppKRLogAdapter();
    KuiklyRenderAdapterManager.krRouterAdapter = new AppKRRouterAdapter();
  }

  onWindowStageCreate(windowStage: window.WindowStage): void {
    windowStage.loadContent('kuikly/pages/Index', (err) => {
      if (err.code) {
        console.error(`loadContent failed: ${err.code} ${err.message}`);
      }
    });
  }
}
