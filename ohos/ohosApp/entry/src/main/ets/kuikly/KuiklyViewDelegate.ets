import {
  IKuiklyViewDelegate,
  KRRenderModuleExportCreator,
  KRRenderViewExportCreator,
} from '@kuikly-open/render';
import { TymeModuleAdapter } from './adapters/TymeModuleAdapter';
import { DatabaseModuleAdapter } from './adapters/DatabaseModuleAdapter';
import { FileModuleAdapter } from './adapters/FileModuleAdapter';

export class KuiklyViewDelegate extends IKuiklyViewDelegate {
  getCustomRenderViewCreatorRegisterMap(): Map<string, KRRenderViewExportCreator> {
    return new Map();
  }

  getCustomRenderModuleCreatorRegisterMap(): Map<string, KRRenderModuleExportCreator> {
    const map: Map<string, KRRenderModuleExportCreator> = new Map();
    map.set(TymeModuleAdapter.MODULE_NAME, () => new TymeModuleAdapter());
    map.set(DatabaseModuleAdapter.MODULE_NAME, () => new DatabaseModuleAdapter());
    map.set(FileModuleAdapter.MODULE_NAME, () => new FileModuleAdapter());
    return map;
  }
}
