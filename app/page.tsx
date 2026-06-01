export default function Page() {
  return (
    <main className="flex min-h-screen items-center justify-center bg-black px-6 text-neutral-400">
      <div className="flex w-full max-w-md flex-col items-start gap-8">
        <h1 className="text-balance text-2xl font-semibold tracking-tight text-white">
          FinTrack
        </h1>
        <p className="text-pretty text-sm leading-relaxed text-neutral-500">
          Personal finance management application.
        </p>
      </div>
    </main>
  )
}
