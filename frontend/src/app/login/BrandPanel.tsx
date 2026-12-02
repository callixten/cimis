/**
 * The left half of the sign-in screen (Ikimina's layout): what CIMIS is for, for whoever is about
 * to sign in. Text only; below `lg` it gives way so a phone gets straight to the fields.
 */
const PILLARS = [
  {
    title: 'Plan',
    body: 'Schemes of work and lesson plans generated from the official curriculum, not typed from scratch.',
  },
  {
    title: 'Record',
    body: 'Teachers record the lessons they actually taught; head teachers validate them.',
  },
  {
    title: 'Monitor',
    body: 'Syllabus coverage from validated lessons, from one class up to the whole country.',
  },
  {
    title: 'Forecast',
    body: 'A transparent, rule-based forecast of whether the syllabus will finish before the term ends.',
  },
];

export function BrandPanel() {
  return (
    <aside className="hidden flex-col bg-gradient-to-b from-[#0e6b4c] via-[#0a5038] to-[#062a1e] px-12 py-14 text-white lg:flex xl:px-20">
      <div className="mx-auto my-auto w-full max-w-xl">
        <p className="text-sm font-medium uppercase tracking-[0.25em] text-[#c9a85c]">CIMIS · Rwanda</p>
        <h2 className="mt-3 text-4xl font-extrabold leading-tight tracking-tight xl:text-5xl">
          Every lesson taught, every syllabus on track
        </h2>
        <p className="mt-5 text-lg leading-relaxed text-slate-300">
          The Curriculum Implementation Management Information System connects the official
          curriculum and the academic calendar with what is really taught in each classroom.
        </p>

        <dl className="mt-10 grid gap-6 sm:grid-cols-2">
          {PILLARS.map((pillar) => (
            <div key={pillar.title} className="border-l-2 border-[#c9a85c]/70 pl-4">
              <dt className="font-semibold text-white">{pillar.title}</dt>
              <dd className="mt-1 text-sm leading-relaxed text-slate-300">{pillar.body}</dd>
            </div>
          ))}
        </dl>
      </div>
    </aside>
  );
}
