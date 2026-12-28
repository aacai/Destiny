import { fileIo as fs } from '@kit.CoreFileKit';
import { util } from '@kit.ArkTS';
import { KRAny, KuiklyRenderBaseModule, KuiklyRenderCallback } from '@kuikly-open/render';
import { hilog } from '@kit.PerformanceAnalysisKit';

const DOMAIN = 0x0000;
const TAG = 'DestinyFile';

interface PathParam {
  path: string;
}

interface WriteParam {
  path: string;
  content: string;
}

interface ListParam {
  dir: string;
}

/** 文件能力：@ohos.file.fs，供导入导出/备份/缓存使用。 */
export class FileModuleAdapter extends KuiklyRenderBaseModule {
  static readonly MODULE_NAME = 'KRFileModule';

  syncMode(): boolean {
    return true;
  }

  call(method: string, params: KRAny, callback: KuiklyRenderCallback | null): KRAny {
    try {
      const obj = (params === null || params === undefined) ? '{}' : (params as string);
      switch (method) {
        case 'filesDir':
          return this.controller?.getUIAbilityContext()?.filesDir ?? '';
        case 'readText':
          return this.readText((JSON.parse(obj) as PathParam).path);
        case 'writeText': {
          const p = JSON.parse(obj) as WriteParam;
          return this.writeText(p.path, p.content);
        }
        case 'list':
          return this.list((JSON.parse(obj) as ListParam).dir);
        case 'delete':
          return this.delete((JSON.parse(obj) as PathParam).path);
        default:
          return null;
      }
    } catch (err) {
      const msg = err instanceof Error ? err.message : `${err}`;
      hilog.error(DOMAIN, TAG, 'call %{public}s failed: %{public}s', method, msg);
      return method === 'list' ? JSON.stringify({ ok: false, error: msg }) : null;
    }
  }

  private ensureParent(path: string): void {
    const idx = path.lastIndexOf('/');
    if (idx > 0) {
      const parent = path.substring(0, idx);
      try {
        fs.accessSync(parent);
      } catch (e) {
        fs.mkdirSync(parent, true);
      }
    }
  }

  private readText(path: string): string | null {
    const file = fs.openSync(path, fs.OpenMode.READ_ONLY);
    try {
      const stat = fs.statSync(path);
      const buf = new ArrayBuffer(stat.size);
      const len = fs.readSync(file.fd, buf);
      const decoder = util.TextDecoder.create('utf-8');
      return decoder.decodeToString(new Uint8Array(buf, 0, len));
    } finally {
      fs.closeSync(file);
    }
  }

  private writeText(path: string, content: string): boolean {
    this.ensureParent(path);
    const file = fs.openSync(path, fs.OpenMode.CREATE | fs.OpenMode.TRUNC | fs.OpenMode.WRITE_ONLY);
    try {
      const bytes = util.TextEncoder.create().encodeInto(content);
      fs.writeSync(file.fd, bytes.buffer);
      return true;
    } finally {
      fs.closeSync(file);
    }
  }

  private list(dir: string): string {
    fs.accessSync(dir);
    const names = fs.listFileSync(dir);
    return JSON.stringify({ ok: true, names: names });
  }

  private delete(path: string): boolean {
    fs.accessSync(path);
    fs.unlinkSync(path);
    return true;
  }
}
