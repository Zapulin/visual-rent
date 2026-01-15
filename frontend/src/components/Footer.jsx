export default function Footer() {
  const year = new Date().getFullYear();

  return (
    <footer className="bg-brand-dark text-white text-center py-4 mt-auto">
      <p className="text-sm">
        &copy; {year} <span className="text-brand-primary">Git&Run</span>. All rights reserved.
      </p>
    </footer>
  );
}