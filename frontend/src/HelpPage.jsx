const questions = [
    ['How long are my seats held?',
        'For 5 minutes from the moment you press "Hold seats and pay". Nobody else can take them in that time.'],
    ['What happens if the time runs out?',
        'Your seats go back on sale. You can pick them again if they are still free.'],
    ['How many seats can I book?',
        'Up to 6 seats at a time.'],
    ['Someone took my seat while I was choosing. Why?',
        'Choosing a seat on the map does not reserve it. It is yours once you press "Hold seats and pay".'],
    ['Can I be charged twice if I press Pay again?',
        'No. Each hold can be paid for only once, however many times the button is pressed.'],
    ['Where do I find my booking?',
        'Open the account menu at the top right and choose "My bookings".'],
    ['Can I cancel?',
        'Yes, any time before the event starts. Open the ticket and choose "Cancel booking". Your seats go back on sale.'],
]

export default function HelpPage() {
    return (
        <main className="narrow">
            <h1>Help</h1>
            <div className="questions">
                {questions.map(([question, answer]) => (
                    <details key={question}>
                        <summary>{question}</summary>
                        <p>{answer}</p>
                    </details>
                ))}
            </div>
        </main>
    )
}