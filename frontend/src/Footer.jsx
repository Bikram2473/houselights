export default function Footer() {
    return (
        <footer>
            <div className="footer-columns">
                <div>
                    <a className="logo" href="#/">House<span>lights</span></a>
                    <p>Lights down. Show on. Your seat is safe while you pay.</p>
                </div>
                <nav aria-label="Account">
                    <h2>Your account</h2>
                    <a href="#/profile">Profile</a>
                    <a href="#/bookings">My bookings</a>
                </nav>
                <nav aria-label="Support">
                    <h2>Support</h2>
                    <a href="#/help">Help</a>
                    <a href="#/">All events</a>
                </nav>
            </div>
            <p className="footer-note">Demo site: the events are made up and no real payments are taken.</p>
        </footer>
    )
}