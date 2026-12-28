export default function AccountMenu({ user, onLogOut }) {
    return (
        <>
            <button className="avatar" popoverTarget="account-menu" aria-label="Your account">
                {user?.name[0].toUpperCase()}
            </button>

            {/* The browser closes a popover by itself on Escape or a click outside it. */}
            <div id="account-menu" className="menu" popover="auto"
                 onClick={(e) => e.currentTarget.hidePopover()}>
                {user && (
                    <p>
                        <strong>{user.name}</strong>
                        <span className="muted">{user.email}</span>
                    </p>
                )}
                <a href="#/profile">Profile</a>
                <a href="#/bookings">My bookings</a>
                <a href="#/help">Help</a>
                <button onClick={onLogOut}>Log out</button>
            </div>
        </>
    )
}