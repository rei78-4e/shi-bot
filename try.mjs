import { handle } from "./dist/worker.mjs";

const [name, ...rest] = process.argv.slice(2);
const options = rest.map((a) => {
  const [key, ...v] = a.split("=");
  const s = v.join("=");
  return /^-?\d+$/.test(s)
    ? { name: key, type: 4, value: Number(s) }
    : { name: key, type: 3, value: s };
});
console.log(await handle({ type: 2, data: { name, options } }));
