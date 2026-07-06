import "./globals.css";
import { AuthProvider } from "./providers";
import Nav from "./Nav";

export const metadata = {
  title: "Sriram College — Attendance",
  description: "Student attendance management system for Sriram College.",
};

export default function RootLayout({ children }) {
  return (
    <html lang="en">
      <body>
        <AuthProvider>
          <header className="site-header">
            <a className="brand" href="/">
              <span className="brand-mark">SC</span>
              <div>
                <div className="brand-name">Sriram College</div>
                <div className="brand-sub">Attendance Management System</div>
              </div>
            </a>
            <Nav />
          </header>
          <main className="site-main">{children}</main>
          <footer className="site-footer">
            © 2026 Sriram College. One enrollment per student &amp; per device.
          </footer>
        </AuthProvider>
      </body>
    </html>
  );
}
