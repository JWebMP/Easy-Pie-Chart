// Shared by the specs: the harness page without the browser's automatic /favicon.ico request turning into a console error.
const { openFixture, assertCleanLoad, closeBrowser } = await import(process.env.JWEBMP_BROWSER_HARNESS);
export { assertCleanLoad, closeBrowser };
export const dir = process.env.PLUGIN_DIR;
export const open = (name, options = {}) => openFixture(dir, name, {
  ...options,
  extraRoutes: { '/favicon.ico': (req, res) => { res.writeHead(204); res.end(); return true; }, ...options.extraRoutes },
});
