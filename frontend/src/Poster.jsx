// Original artwork for the sample events, drawn on a 300 x 400 canvas.
const posters = {
    e1: { background: '#0e4a5c', art: (
            <>
                <circle cx="215" cy="95" r="52" fill="#ffe3a3" />
                <g stroke="#7fc4d1" strokeWidth="3" strokeLinecap="round">
                    <path d="M40 40l-14 44M95 20l-14 44M150 50l-14 44M70 120l-14 44M265 170l-14 44M280 60l-14 44M30 210l-14 44" />
                </g>
                <g transform="rotate(24 150 230)">
                    <rect x="140" y="60" width="20" height="150" rx="6" fill="#5b2d1a" />
                    <circle cx="150" cy="215" r="44" fill="#e8743b" />
                    <circle cx="150" cy="275" r="58" fill="#e8743b" />
                    <circle cx="150" cy="250" r="18" fill="#5b2d1a" />
                    <path d="M144 62v230M150 62v230M156 62v230" stroke="#ffe3a3" strokeWidth="1.5" />
                </g>
            </>
        ) },
    e2: { background: '#ffc629', art: (
            <>
                <path d="M150 0L20 400h260z" fill="#ffe08a" />
                <rect x="140" y="170" width="20" height="230" fill="#26212e" />
                <rect x="112" y="60" width="76" height="120" rx="38" fill="#26212e" />
                <path d="M112 104h76M112 124h76M122 82h56" stroke="#ffc629" strokeWidth="4" />
                <path d="M60 110q-22 26 0 52M38 94q-36 42 0 84M240 110q22 26 0 52M262 94q36 42 0 84"
                      stroke="#e5383b" strokeWidth="9" fill="none" strokeLinecap="round" />
            </>
        ) },
    e3: { background: '#24215c', art: (
            <>
                <circle cx="235" cy="70" r="30" fill="#f4f1ff" />
                <path d="M0 400V270h40v-40h45v60h40v-90h50v70h45v-50h40v40h40v140z" fill="#3a3691" />
                <path d="M150 92v-32" stroke="#ff8a5c" strokeWidth="6" />
                <circle cx="150" cy="54" r="10" fill="#ff8a5c" />
                <rect x="80" y="92" width="140" height="110" rx="24" fill="#ff8a5c" />
                <rect x="98" y="116" width="104" height="48" rx="24" fill="#24215c" />
                <circle cx="126" cy="140" r="12" fill="#7dffe0" />
                <circle cx="174" cy="140" r="12" fill="#7dffe0" />
                <rect x="126" y="178" width="48" height="8" rx="4" fill="#24215c" />
                <rect x="98" y="212" width="104" height="80" rx="16" fill="#e76f45" />
            </>
        ) },
    e4: { background: '#f3a7b1', art: (
            <>
                <path d="M0 0h70q10 150-70 290zM300 0h-70q-10 150 70 290z" fill="#b4233f" />
                <path d="M0 0h300v34q-37 26-75 0-38 26-75 0-38 26-75 0-38 26-75 0z" fill="#8c1730" />
                <path d="M75 230l-14-104 48 44 41-70 41 70 48-44-14 104z" fill="#fffaf0" />
                <path d="M109 170l41 60 41-60M75 230l34-60M225 230l-34-60" stroke="#e2c9b4" strokeWidth="3" fill="none" />
                <rect x="75" y="230" width="150" height="24" fill="#ffd166" />
            </>
        ) },
    e5: { background: '#ff6338', art: (
            <>
                <circle cx="150" cy="170" r="130" fill="#1f1a24" />
                <g fill="none" stroke="#4a4152" strokeWidth="3">
                    <circle cx="150" cy="170" r="112" />
                    <circle cx="150" cy="170" r="94" />
                    <circle cx="150" cy="170" r="76" />
                </g>
                <circle cx="150" cy="170" r="48" fill="#ffd23f" />
                <circle cx="150" cy="170" r="8" fill="#1f1a24" />
                <path d="M268 30l-14 120-48 44" stroke="#fff3e6" strokeWidth="10" fill="none" strokeLinecap="round" />
            </>
        ) },
    e6: { background: '#a7e3c4', art: (
            <>
                <path d="M40 400q0-90 110-90t110 90z" fill="#f25f4c" />
                <ellipse cx="150" cy="190" rx="78" ry="96" fill="#c98256" />
                <path d="M72 170q0-90 78-90t78 90q-30-46-78-46t-78 46z" fill="#e9e6df" />
                <g fill="#fffdf7" stroke="#20312a" strokeWidth="7">
                    <rect x="82" y="162" width="58" height="42" rx="14" />
                    <rect x="160" y="162" width="58" height="42" rx="14" />
                    <path d="M140 180h20" />
                </g>
                <circle cx="114" cy="184" r="6" fill="#20312a" />
                <circle cx="184" cy="184" r="6" fill="#20312a" />
                <path d="M150 228q-24-14-54 14 32 10 54-4 22 14 54 4-30-28-54-14z" fill="#e9e6df" />
            </>
        ) },
    e7: { background: '#f2b48c', art: (
            <>
                <circle cx="80" cy="120" r="38" fill="#fff1d6" />
                <path d="M160 92L300 30v110z" fill="#fff1d6" />
                <path d="M130 300l12-180h36l12 180z" fill="#fdfaf4" />
                <path d="M138 180h44l3 40h-50zM132 262h56l3 38h-61z" fill="#d1495b" />
                <rect x="140" y="82" width="40" height="38" fill="#24505f" />
                <path d="M134 82l26-26 26 26z" fill="#d1495b" />
                <path d="M60 310q100-44 200 0z" fill="#3c2f2f" />
                <path d="M0 300q38-20 75 0t75 0 75 0 75 0v100H0z" fill="#24505f" />
            </>
        ) },
    e8: { background: '#5a2a5f', art: (
            <>
                <g transform="rotate(-10 110 150)">
                    <path d="M50 80q60-26 120 0 6 120-60 150-66-30-60-150z" fill="#f7e7ce" />
                    <path d="M70 124q16-16 32 0-16 12-32 0zM118 124q16-16 32 0-16 12-32 0z" fill="#5a2a5f" />
                    <path d="M82 166q28 34 56 0-28 12-56 0z" fill="#5a2a5f" />
                </g>
                <g transform="rotate(12 200 210)">
                    <path d="M140 140q60-26 120 0 6 120-60 150-66-30-60-150z" fill="#e0a526" />
                    <path d="M160 184q16-16 32 0-16 12-32 0zM208 184q16-16 32 0-16 12-32 0z" fill="#5a2a5f" />
                    <path d="M172 246q28-34 56 0-28-12-56 0z" fill="#5a2a5f" />
                </g>
            </>
        ) },
}

const plain = { background: '#2447d8', art: <circle cx="150" cy="170" r="90" fill="#9db2ff" /> }

const posterFor = (event) => posters[event.id.slice(-2)] ?? plain

export const posterColor = (event) => posterFor(event).background

export default function Poster({ event }) {
    const { background, art } = posterFor(event)
    return (
        <div className="poster" style={{ background }}>
            <svg viewBox="0 0 300 400" aria-hidden="true">{art}</svg>
            <span>{event.name}</span>
        </div>
    )
}