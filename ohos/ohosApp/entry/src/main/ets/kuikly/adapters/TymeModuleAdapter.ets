import {
  ChildLimit,
  DecadeFortune,
  Gender,
  HeavenStem,
  SixtyCycle,
  SixtyCycleYear,
  SolarTerm,
  SolarTime,
} from 'tyme4oh';
import { KRAny, KuiklyRenderBaseModule, KuiklyRenderCallback } from '@kuikly-open/render';
import { hilog } from '@kit.PerformanceAnalysisKit';

const DOMAIN = 0x0000;
const TAG = 'DestinyTyme';

interface BaziInput {
  year: number;
  month: number;
  day: number;
  hour: number;
  minute: number;
  second: number;
  gender: string;
}

interface CalendarInput {
  year?: number;
  month?: number;
  day?: number;
  hour?: number;
  minute?: number;
  second?: number;
}

interface NatalCycle {
  title: string;
  cycle: SixtyCycle;
}

interface PillarItem {
  title: string;
  name: string;
  stem: string;
  branch: string;
  stemGod: string;
  branchGod: string;
  hideBrief: string;
  isDayPillar: boolean;
}

interface DecadeItem {
  index: number;
  startAge: number;
  endAge: number;
  startYear: number;
  endYear: number;
  name: string;
  stemGod: string;
  branchGod: string;
}

interface YearItem {
  year: number;
  age: number;
  name: string;
  stemGod: string;
  branchGod: string;
  hideBrief: string;
}

interface MonthItem {
  index: number;
  label: string;
  termName: string;
  name: string;
  stemGod: string;
  branchGod: string;
}

interface SelectionItem {
  decadeIndex: number;
  yearIndex: number;
  monthIndex: number;
}

interface EightCharResult {
  solarLabel: string;
  termLabel: string;
  gender: string;
  qiYunLabel: string;
  pillars: PillarItem[];
  decades: DecadeItem[];
  years: YearItem[];
  months: MonthItem[];
  selection: SelectionItem;
}

interface CalendarResult {
  pillars: string[];
  lunarMonth: number;
  lunarDay: number;
  yearBranch: number;
  hourBranch: number;
  week: string;
  fuBranch: number;
  fuTerm: string;
  fuYang: boolean;
  civilStem: number;
  solar: string;
  lunar: string;
  term: string;
  sixtyCycle: string;
}

function stemGod(dayStem: HeavenStem, target: HeavenStem): string {
  return dayStem.getTenStar(target).getName();
}

function branchGod(dayStem: HeavenStem, cycle: SixtyCycle): string {
  return dayStem.getTenStar(cycle.getEarthBranch().getHideHeavenStemMain()).getName();
}

function hideBrief(cycle: SixtyCycle): string {
  return cycle.getEarthBranch().getHideHeavenStems()
    .map((h) => h.getHeavenStem().getName())
    .join('');
}

function pad2(v: number): string {
  return v < 10 ? `0${v}` : `${v}`;
}

/**
 * 历法与八字排盘：使用鸿蒙官方生态 tyme4oh（6tail，同源 tyme4kt）。
 * 主应用 bazi-core/FlowBuilder 的鸿蒙等价实现。
 */
export class TymeModuleAdapter extends KuiklyRenderBaseModule {
  static readonly MODULE_NAME = 'KRTymeModule';

  syncMode(): boolean {
    return true;
  }

  call(method: string, params: KRAny, callback: KuiklyRenderCallback | null): KRAny {
    try {
      const raw = (params === null || params === undefined) ? '{}' : (params as string);
      switch (method) {
        case 'eightChar':
          return this.eightChar(JSON.parse(raw) as BaziInput);
        case 'calendarInfo':
          return this.calendarInfo(JSON.parse(raw) as CalendarInput);
        default:
          return null;
      }
    } catch (err) {
      const msg = err instanceof Error ? err.message : `${err}`;
      hilog.error(DOMAIN, TAG, 'call %{public}s failed: %{public}s', method, msg);
      return JSON.stringify({ error: msg });
    }
  }

  private eightChar(input: BaziInput): string {
    const birth = SolarTime.fromYmdHms(
      input.year, input.month, input.day,
      input.hour, input.minute, input.second ?? 0,
    );
    const male = input.gender === '男';
    const child = ChildLimit.fromSolarTime(birth, male ? Gender.MAN : Gender.WOMAN);
    const eightChar = child.getEightChar();
    const dayStem = eightChar.getDay().getHeavenStem();

    const natalCycles: NatalCycle[] = [
      { title: '年柱', cycle: eightChar.getYear() },
      { title: '月柱', cycle: eightChar.getMonth() },
      { title: '日柱', cycle: eightChar.getDay() },
      { title: '时柱', cycle: eightChar.getHour() },
    ];

    const pillars: PillarItem[] = natalCycles.map((entry: NatalCycle): PillarItem => ({
      title: entry.title,
      name: entry.cycle.getName(),
      stem: entry.cycle.getHeavenStem().getName(),
      branch: entry.cycle.getEarthBranch().getName(),
      stemGod: stemGod(dayStem, entry.cycle.getHeavenStem()),
      branchGod: branchGod(dayStem, entry.cycle),
      hideBrief: hideBrief(entry.cycle),
      isDayPillar: entry.title === '日柱',
    }));

    const decades: DecadeItem[] = [];
    for (let i = 0; i < 12; i++) {
      const d = DecadeFortune.fromChildLimit(child, i);
      const cycle = d.getSixtyCycle();
      decades.push({
        index: i,
        startAge: d.getStartAge(),
        endAge: d.getEndAge(),
        startYear: d.getStartSixtyCycleYear().getYear(),
        endYear: d.getEndSixtyCycleYear().getYear(),
        name: cycle.getName(),
        stemGod: stemGod(dayStem, cycle.getHeavenStem()),
        branchGod: branchGod(dayStem, cycle),
      });
    }

    const nowYear = new Date().getFullYear();
    let decadeIndex = decades.findIndex((d: DecadeItem): boolean =>
      nowYear >= d.startYear && nowYear <= d.endYear);
    if (decadeIndex < 0) {
      decadeIndex = 0;
    }
    const decade = decades[decadeIndex];
    const decadeFortune = DecadeFortune.fromChildLimit(child, decadeIndex);

    const years: YearItem[] = [];
    for (let i = 0; i < 10; i++) {
      const y = decadeFortune.getStartSixtyCycleYear().next(i);
      const cycle = y.getSixtyCycle();
      years.push({
        year: y.getYear(),
        age: decade.startAge + i,
        name: cycle.getName(),
        stemGod: stemGod(dayStem, cycle.getHeavenStem()),
        branchGod: branchGod(dayStem, cycle),
        hideBrief: hideBrief(cycle),
      });
    }

    const yearCycles = SixtyCycleYear.fromYear(nowYear);
    const months: MonthItem[] = yearCycles.getMonths().map((m, i): MonthItem => {
      const term = SolarTerm.fromIndex(nowYear, 3 + m.getIndexInYear() * 2);
      const termDay = term.getSolarDay();
      const cycle = m.getSixtyCycle();
      return {
        index: i,
        label: `${termDay.getMonth()}.${termDay.getDay()}`,
        termName: term.getName(),
        name: cycle.getName(),
        stemGod: stemGod(dayStem, cycle.getHeavenStem()),
        branchGod: branchGod(dayStem, cycle),
      };
    });

    const end = child.getEndTime();
    const yearsCount = child.getYearCount();
    const monthsCount = child.getMonthCount();
    const ageText = monthsCount > 0 ? `${yearsCount}.${monthsCount}` : `${yearsCount}`;
    const qiYunLabel = `${end.getYear()}年${pad2(end.getMonth())}月${pad2(end.getDay())}日 (${ageText})岁 起运`;

    const lunarDay = birth.getSolarDay().getLunarDay();
    const term = birth.getTerm();

    const result: EightCharResult = {
      solarLabel: `${input.year}年${input.month}月${input.day}日 ${pad2(input.hour)}:${pad2(input.minute)}`,
      termLabel: `${term.getName()} · ${lunarDay.getLunarMonth().getLunarYear().getName()}${lunarDay.getName()}`,
      gender: input.gender,
      qiYunLabel: qiYunLabel,
      pillars: pillars,
      decades: decades,
      years: years,
      months: months,
      selection: { decadeIndex: decadeIndex, yearIndex: 0, monthIndex: 0 },
    };
    return JSON.stringify(result);
  }

  private calendarInfo(input: CalendarInput): string {
    const now = new Date();
    const year = input.year ?? now.getFullYear();
    const month = input.month ?? (now.getMonth() + 1);
    const day = input.day ?? now.getDate();
    const hour = input.hour ?? now.getHours();
    const minute = input.minute ?? now.getMinutes();
    const solar = SolarTime.fromYmdHms(year, month, day, hour, minute, input.second ?? 0);
    const lunarDay = solar.getSolarDay().getLunarDay();
    const term = solar.getTerm();
    const lunarHour = solar.getLunarHour();
    const eight = lunarHour.getEightChar();
    const sixtyCycle = eight.getDay();
    // 子初换日。拆补取符头日开始时（前一晚 23 时）所在节气。
    const chartDay = solar.getSolarDay().next(hour === 23 ? 1 : 0);
    const cycle = chartDay.getSixtyCycleDay().getSixtyCycle();
    const fu = chartDay.next(-(cycle.getHeavenStem().getIndex() % 5));
    const start = fu.next(-1);
    const fuTerm = SolarTime.fromYmdHms(start.getYear(), start.getMonth(), start.getDay(), 23, 0, 0).getTerm();
    const monthInfo = lunarHour.getLunarDay().getLunarMonth();
    const result: CalendarResult = {
      pillars: [eight.getYear().getName(), eight.getMonth().getName(), sixtyCycle.getName(), eight.getHour().getName()],
      lunarMonth: monthInfo.getMonthValue(),
      lunarDay: lunarHour.getLunarDay().getDay(),
      yearBranch: monthInfo.getLunarYear().getSixtyCycle().getEarthBranch().getIndex(),
      hourBranch: lunarHour.getIndexInDay() % 12,
      week: solar.getSolarDay().getWeek().getName(),
      fuBranch: fu.getSixtyCycleDay().getSixtyCycle().getEarthBranch().getIndex(),
      fuTerm: fuTerm.getName(),
      fuYang: fuTerm.getIndex() < 12,
      civilStem: cycle.getHeavenStem().getIndex(),
      solar: `${year}-${pad2(month)}-${pad2(day)} ${pad2(hour)}:${pad2(minute)}`,
      lunar: `${lunarDay.getLunarMonth().getLunarYear().getName()}${lunarDay.getName()}`,
      term: term.getName(),
      sixtyCycle: sixtyCycle.getName(),
    };
    return JSON.stringify(result);
  }
}
