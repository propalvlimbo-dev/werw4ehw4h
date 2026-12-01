// Подставляет плейсхолдеры вида %player%, %count% и генератор случайных
// чисел {rand:min:max} в шаблоны команд из config.yaml перед отправкой по RCON.

function randomInt(min, max) {
  const lo = Math.ceil(Math.min(min, max));
  const hi = Math.floor(Math.max(min, max));
  return Math.floor(Math.random() * (hi - lo + 1)) + lo;
}

export function renderCommand(template, vars = {}) {
  let cmd = template;

  // {rand:min:max} -> случайное целое число
  cmd = cmd.replace(/\{rand:(-?\d+):(-?\d+)\}/g, (_, a, b) => String(randomInt(Number(a), Number(b))));

  // %placeholder%
  for (const [key, value] of Object.entries(vars)) {
    cmd = cmd.replaceAll(`%${key}%`, String(value ?? ""));
  }

  // убираем ведущий слэш, если его случайно оставили в конфиге
  return cmd.replace(/^\//, "");
}

export function renderCommands(templates = [], vars = {}) {
  return templates.map((t) => renderCommand(t, vars));
}
